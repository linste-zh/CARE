package linstezh;

import com.j256.ormlite.jdbc.JdbcConnectionSource;

import javafx.application.Application;
import linstezh.businessLogicObjects.Experiment.Experiment;
import linstezh.database.DatabaseManager;

import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

public class Main{
    private static final Logger logger = Logger.getLogger("MainLogger");

    static void main(String[] args) throws Exception {
        DatabaseManager db = DatabaseManager.getInstance();

        try {
            JdbcConnectionSource dbSource = new JdbcConnectionSource("jdbc:sqlite:database/database.db");
            db.setUpDatabaseConnection(dbSource);
            db.initTables();
        }catch(java.sql.SQLException ex){
            logger.log(Level.SEVERE, ex.getMessage(), ex);
            finish();
        }

        List<Experiment> allExperiments = db.getAllExperiments();

        Experiment currentExperiment = db.loadExperiment(allExperiments.getLast());
        App.init(currentExperiment, db);
        Application.launch(App.class, args);
    }

    public static void finish(){
        try {
            DatabaseManager.getInstance().close();
        }catch(Exception e){
            logger.log(Level.SEVERE, e.getMessage(), e);
            System.exit(1);
        }
        System.exit(0);
    }
}