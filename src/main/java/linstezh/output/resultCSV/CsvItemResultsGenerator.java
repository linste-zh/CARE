package linstezh.output.resultCSV;

import linstezh.businessLogicObjects.Item.ExperimentItem;
import linstezh.businessLogicObjects.Item.ItemInterface;
import linstezh.businessLogicObjects.Item.ItemType;
import linstezh.businessLogicObjects.Section.SectionInterface;
import linstezh.executionManagers.ExperimentManager;

import java.util.ArrayList;
import java.util.List;

public class CsvItemResultsGenerator implements CsvResultsGenerator{
    public List<String[]> generate(ExperimentManager manager) {
        List<String[]> csvRows = new ArrayList<>();
        csvRows.add(CsvItemRowGenerator.generateHeaders());
        for (SectionInterface section : manager.getSections()) {
            for (ItemInterface item : section.getItems()) {
                if (item.getType() == ItemType.EXPERIMENT) {
                    ExperimentItem expItem = (ExperimentItem) item;
                    csvRows.add(CsvItemRowGenerator.generateFullRow(
                            manager.getExperimentTitle(),
                            manager.getParticipantName(),
                            section.getName(),
                            expItem,
                            manager.getEvalResponseOfItem(expItem),
                            manager.getMemResponseOfItem(expItem)
                    ));
                } else {
                    csvRows.add(CsvItemRowGenerator.generateRow(
                            manager.getExperimentTitle(),
                            manager.getParticipantName(),
                            section.getName(),
                            item
                    ));
                }
            }
        }
        return csvRows;
    }

    public ResultType resultsType(){
        return ResultType.ITEMISED;
    }

}
