package linstezh.output.resultCSV;

import linstezh.businessLogicObjects.Experiment.Experiment;
import linstezh.businessLogicObjects.Section.Section;
import linstezh.businessLogicObjects.Section.SectionInterface;
import linstezh.executionManagers.ExperimentManager;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CsvAggregatedResultsGeneratorTest {
    @Property
    void generate(@ForAll @IntRange(min = 0, max = 100) int nrSections){
        ExperimentManager mockExpr = mock(ExperimentManager.class);

        List<SectionInterface> mockSections = new ArrayList<>();
        for(int i = 0; i < nrSections; i++){
            mockSections.add(mock(Section.class));
        }

        when(mockExpr.getSections()).thenReturn(mockSections);

        CsvAggregatedResultsGenerator csvGen = new CsvAggregatedResultsGenerator();

        try (MockedStatic<CsvAggregatedRowGenerator> rowGen = Mockito.mockStatic(CsvAggregatedRowGenerator.class)) {
            csvGen.generate(mockExpr);

            rowGen.verify(CsvAggregatedRowGenerator::generateHeaders, times(1));
            rowGen.verify(() -> CsvAggregatedRowGenerator.generateRow(any(), any(), any(), any(), any()), times(nrSections));
        }
    }
}
