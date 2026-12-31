package linstezh.database.dao;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcConnectionSource;
import linstezh.database.dbo.ExperimentDBO;
import linstezh.exceptions.databaseIdException;
import net.jqwik.api.ForAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class ExperimentDAOTest {
    //TODO: more extensive DB based testing with mock objects and states

    ExperimentDAO expDAO;
    Dao<ExperimentDBO, Integer> dao;
    JdbcConnectionSource mockSource = mock(JdbcConnectionSource .class);

    @BeforeEach
    void setUpDAO(){
        try (MockedStatic<DaoManager> mockedDaoManager = mockStatic(DaoManager.class)) {
            dao = mock(Dao.class);
            mockedDaoManager.when(DaoManager.createDao(mockSource, ExperimentDBO.class)).thenReturn(dao);

            expDAO = new ExperimentDAO(mockSource);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    List<ExperimentDBO> createExperimentDBOs(int n){
        List<ExperimentDBO> dbos = new ArrayList<>();
        for(int i = 0; i < n; i++){
            dbos.add(new ExperimentDBO(i, Integer.toString(i), i));
        }
        return dbos;
    }

    @Test
    void checkSrc(){
        assertEquals(mockSource, expDAO.getSrc());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 5, 50, 100}) // six numbers
    void getAll(int n) throws SQLException {
        List<ExperimentDBO> dbos = createExperimentDBOs(n);
        when(dao.queryForAll()).thenReturn(dbos);

        assertEquals(dbos, expDAO.getAll());
    }

    @Test
    void getByIdValid() throws SQLException {
        ExperimentDBO dbo = new ExperimentDBO(1, "1", 1000);
        when(dao.queryForId(1)).thenReturn(dbo);

        assertEquals(dbo, expDAO.getByID(dbo.getID()));
    }

    @Test
    void getByIdInvalid() throws SQLException {
        when(dao.queryForId(anyInt())).thenReturn(null);

        assertThrows(databaseIdException.class, () -> expDAO.getByID(1));
    }
}
