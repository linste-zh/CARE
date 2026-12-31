package linstezh.database;

import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcConnectionSource;
import linstezh.database.dao.ExperimentDAO;
import linstezh.database.dao.ExperimentItemDAO;
import linstezh.database.dao.ItemDAO;
import linstezh.database.dao.SectionDAO;
import linstezh.database.dbo.ExperimentDBO;
import linstezh.database.dbo.ExperimentItemDBO;
import linstezh.database.dbo.ItemDBO;
import linstezh.database.dbo.SectionDBO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class DatabaseManagerTest {
    DatabaseManager dbManager;
    JdbcConnectionSource mockSource;
    ExperimentDAO expDAOMock;
    SectionDAO secDAOMock;
    ItemDAO itDAOMock;
    ExperimentItemDAO expItDAOMock;

    @BeforeEach
    void setUpMockedDBManager(){
        mockSource = mock(JdbcConnectionSource.class);
        dbManager = DatabaseManager.getInstance();

        try (MockedConstruction<ExperimentDAO> expDAOSConstr = mockConstruction(ExperimentDAO.class);
                MockedConstruction<SectionDAO> secDAOConstr = mockConstruction(SectionDAO.class);
                MockedConstruction<ItemDAO> itemDAOConstr = mockConstruction(ItemDAO.class);
                MockedConstruction<ExperimentItemDAO> expItemDAOConstr = mockConstruction(ExperimentItemDAO.class)) {
            dbManager.setUpDatabaseConnection(mockSource);

            expDAOMock = expDAOSConstr.constructed().getFirst();
            secDAOMock = secDAOConstr.constructed().getFirst();
            itDAOMock = itemDAOConstr.constructed().getFirst();
            expItDAOMock = expItemDAOConstr.constructed().getFirst();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @AfterEach
    void resetDBManager(){
        DatabaseManager.resetInstance();
    }

    @Test
    void usesInjectedSource() {
        assertSame(mockSource, dbManager.getConnectionSource());
    }


    @Test
    void getAllExperiment() throws SQLException {
        List<ExperimentDBO> exps = new ArrayList<>(List.of(new ExperimentDBO(), new ExperimentDBO(), new ExperimentDBO()));

        when(expDAOMock.getAll()).thenReturn(exps);
        assertEquals(3, dbManager.getAllExperiments().size());
    }

    //TODO: more extensive DB based testing with mock objects and states

}
