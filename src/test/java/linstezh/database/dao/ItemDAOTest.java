package linstezh.database.dao;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcConnectionSource;
import linstezh.businessLogicObjects.ActiveExperiment.EvalType;
import linstezh.businessLogicObjects.Item.ItemType;
import linstezh.database.dbo.ExperimentItemDBO;
import linstezh.database.dbo.ItemDBO;
import linstezh.database.dbo.SectionDBO;
import linstezh.exceptions.databaseIdException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

public class ItemDAOTest {
    //TODO: more extensive DB based testing with mock objects and states

    ItemDAO itemDAO;
    Dao<ItemDBO, Integer> dao;
    JdbcConnectionSource mockSource = mock(JdbcConnectionSource .class);

    @BeforeEach
    void setUpDAO(){
        try (MockedStatic<DaoManager> mockedDaoManager = mockStatic(DaoManager.class)) {
            dao = mock(Dao.class);
            mockedDaoManager.when(DaoManager.createDao(mockSource, ItemDBO.class)).thenReturn(dao);

            itemDAO = new ItemDAO(mockSource);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    List<ItemDBO> createItemDBOs(int n){
        List<ItemDBO> dbos = new ArrayList<>();
        for(int i = 0; i < n; i++){
            ItemDBO mock = mock(ItemDBO.class);
            when(mock.getID()).thenReturn(i);
            when(mock.getSectionID()).thenReturn(1);
            dbos.add(mock);
        }
        return dbos;
    }

    @Test
    void checkSrc(){
        assertEquals(mockSource, itemDAO.getSrc());
    }

    @Test
    void getByIdValid() throws SQLException {
        ItemDBO dbo = new ItemDBO(1, mock(SectionDBO.class), ItemType.INFORMATION, 1, "text", "val");
        when(dao.queryForId(1)).thenReturn(dbo);

        assertEquals(dbo, itemDAO.getByID(dbo.getID()));
    }

    @Test
    void getByIdInvalid() throws SQLException {
        when(dao.queryForId(anyInt())).thenReturn(null);

        assertThrows(databaseIdException.class, () -> itemDAO.getByID(1));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 5, 50, 100})
    void getBySectionId(int n) throws SQLException {
        List<ItemDBO> dbos = createItemDBOs(n);
        when(dao.queryForEq(anyString(), anyInt())).thenReturn(dbos);

        assertEquals(dbos, itemDAO.getBySectionID(1));
        assertEquals(n, itemDAO.getBySectionID(1).size());
    }
}
