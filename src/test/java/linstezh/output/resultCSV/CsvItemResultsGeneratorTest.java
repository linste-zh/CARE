package linstezh.output.resultCSV;

import linstezh.businessLogicObjects.Item.ExperimentItem;
import linstezh.businessLogicObjects.Item.Item;
import linstezh.businessLogicObjects.Item.ItemInterface;
import linstezh.businessLogicObjects.Item.ItemType;
import linstezh.businessLogicObjects.Section.Section;
import linstezh.businessLogicObjects.Section.SectionInterface;
import linstezh.executionManagers.ExperimentManager;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.PropertyDefaults;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.Positive;
import net.jqwik.api.constraints.Size;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

@PropertyDefaults(tries = 50)
public class CsvItemResultsGeneratorTest {
    @Property
    void generate(@ForAll @IntRange(min = 0, max = 100) Integer nrSections, @ForAll @Size(max = 20) List<ItemType> itemTypes){
        ExperimentManager mockExpr = mock(ExperimentManager.class);
        int nrExperiment = (int) itemTypes.stream().filter(type -> type == ItemType.EXPERIMENT).count();
        int notExperiment = itemTypes.size() - nrExperiment;

        List<ItemInterface> mockItems = new ArrayList<>();
        ItemInterface item;
        for(ItemType type : itemTypes){
            if(type == ItemType.EXPERIMENT){
                item = mock(ExperimentItem.class);
            }else{
                item = mock(Item.class);
            }
            when(item.getType()).thenReturn(type);
            mockItems.add(item);
        }

        List<SectionInterface> mockSections = new ArrayList<>();
        for(int i = 0; i < nrSections; i++){
            SectionInterface mockSection = mock(Section.class);
            when(mockSection.getItems()).thenReturn(mockItems);
            mockSections.add(mockSection);
        }
        when(mockExpr.getSections()).thenReturn(mockSections);

        CsvItemResultsGenerator csvGen = new CsvItemResultsGenerator();

        try (MockedStatic<CsvItemRowGenerator> rowGen = Mockito.mockStatic(CsvItemRowGenerator.class)) {
            csvGen.generate(mockExpr);

            rowGen.verify(CsvItemRowGenerator::generateHeaders, times(1));
            rowGen.verify(() -> CsvItemRowGenerator.generateRow(any(), any(), any(), any()), times(nrSections * notExperiment));
            rowGen.verify(() -> CsvItemRowGenerator.generateFullRow(any(), any(), any(), any(), any(), any()), times(nrSections * nrExperiment));
        }
    }
}
