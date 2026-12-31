package linstezh.database.dao;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcConnectionSource;
import linstezh.businessLogicObjects.Item.ItemType;
import linstezh.businessLogicObjects.Section.SectionType;
import linstezh.database.dbo.ExperimentDBO;
import linstezh.database.dbo.SectionDBO;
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

public class SectionDAOTest {
    //TODO: more extensive DB based testing with mock objects and states

    SectionDAO sectionDAO;
    Dao<SectionDBO, Integer> dao;
    JdbcConnectionSource mockSource = mock(JdbcConnectionSource .class);

    @BeforeEach
    void setUpDAO(){
        try (MockedStatic<DaoManager> mockedDaoManager = mockStatic(DaoManager.class)) {
            dao = mock(Dao.class);
            mockedDaoManager.when(DaoManager.createDao(mockSource, SectionDBO.class)).thenReturn(dao);

            sectionDAO = new SectionDAO(mockSource);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    List<SectionDBO> createSectionDBOs(int n){
        List<SectionDBO> dbos = new ArrayList<>();
        for(int i = 0; i < n; i++){
            SectionDBO mock = mock(SectionDBO.class);
            when(mock.getID()).thenReturn(i);
            when(mock.getExperimentID()).thenReturn(i);
            dbos.add(mock);
        }
        return dbos;
    }

    @Test
    void checkSrc(){
        assertEquals(mockSource, sectionDAO.getSrc());
    }

    @Test
    void getByIdValid() throws SQLException {
        SectionDBO dbo = new SectionDBO(1, mock(ExperimentDBO.class), SectionType.START, 1, "name");
        when(dao.queryForId(1)).thenReturn(dbo);

        assertEquals(dbo, sectionDAO.getByID(dbo.getID()));
    }

    @Test
    void getByIdInvalid() throws SQLException {
        when(dao.queryForId(anyInt())).thenReturn(null);

        assertThrows(databaseIdException.class, () -> sectionDAO.getByID(1));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 5, 50, 100})
    void getBySectionId(int n) throws SQLException {
        List<SectionDBO> dbos = createSectionDBOs(n);
        when(dao.queryForEq(anyString(), anyInt())).thenReturn(dbos);

        assertEquals(dbos, sectionDAO.getByExperimentID(1));
        assertEquals(n, sectionDAO.getByExperimentID(1).size());
    }

}
