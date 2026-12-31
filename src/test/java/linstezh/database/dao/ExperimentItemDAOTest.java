package linstezh.database.dao;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcConnectionSource;
import linstezh.businessLogicObjects.ActiveExperiment.EvalType;
import linstezh.businessLogicObjects.Item.ExperimentItem;
import linstezh.database.dbo.ExperimentDBO;
import linstezh.database.dbo.ExperimentItemDBO;
import linstezh.database.dbo.ItemDBO;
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
import static org.mockito.Mockito.*;

public class ExperimentItemDAOTest {
    //TODO: more extensive DB based testing with mock objects and states

    ExperimentItemDAO expItemDAO;
    Dao<ExperimentItemDBO, Integer> dao;
    JdbcConnectionSource mockSource = mock(JdbcConnectionSource .class);

    @BeforeEach
    void setUpDAO(){
        try (MockedStatic<DaoManager> mockedDaoManager = mockStatic(DaoManager.class)) {
            dao = mock(Dao.class);
            mockedDaoManager.when(DaoManager.createDao(mockSource, ExperimentItemDBO.class)).thenReturn(dao);

            expItemDAO = new ExperimentItemDAO(mockSource);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    List<ExperimentItemDBO> createExperimentItemDBOs(int n){
        List<ExperimentItemDBO> dbos = new ArrayList<>();
        for(int i = 0; i < n; i++){
            ExperimentItemDBO mock = mock(ExperimentItemDBO.class);
            when(mock.getID()).thenReturn(i);
            when(mock.getBaseItemID()).thenReturn(i);
            dbos.add(mock);
        }
        return dbos;
    }

    @Test
    void checkSrc(){
        assertEquals(mockSource, expItemDAO.getSrc());
    }

    @Test
    void getByIdValid() throws SQLException {
        ExperimentItemDBO dbo = new ExperimentItemDBO(1, mock(ItemDBO.class), "1", EvalType.YES.toString());
        when(dao.queryForId(1)).thenReturn(dbo);

        assertEquals(dbo, expItemDAO.getByID(dbo.getID()));
    }

    @Test
    void getByIdInvalid() throws SQLException {
        when(dao.queryForId(anyInt())).thenReturn(null);

        assertThrows(databaseIdException.class, () -> expItemDAO.getByID(1));
    }

    @Test
    void getByItemIdValid() throws SQLException {
        List<ExperimentItemDBO> dbos = createExperimentItemDBOs(1);
        when(dao.queryForEq(anyString(), anyInt())).thenReturn(dbos);

        assertEquals(dbos.getFirst(), expItemDAO.getByItemID(1));
    }

    @Test
    void getByItemIdNull() throws SQLException {
        when(dao.queryForEq(anyString(), anyInt())).thenReturn(List.of());

        assertThrows(databaseIdException.class, () -> expItemDAO.getByItemID(1));
    }

    @Test
    void getByItemIdMultiple() throws SQLException {
        List<ExperimentItemDBO> dbos = createExperimentItemDBOs(2);
        when(dao.queryForEq(anyString(), anyInt())).thenReturn(dbos);

        assertThrows(databaseIdException.class, () -> expItemDAO.getByItemID(1));
    }
}
