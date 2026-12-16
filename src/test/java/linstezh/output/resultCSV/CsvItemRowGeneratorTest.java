package linstezh.output.resultCSV;

import linstezh.businessLogicObjects.ActiveExperiment.EvalResponse;
import linstezh.businessLogicObjects.ActiveExperiment.ParticipantEvalResponse;
import linstezh.businessLogicObjects.ActiveExperiment.ParticipantMemResponse;
import linstezh.businessLogicObjects.Item.ExperimentItem;
import linstezh.businessLogicObjects.Item.Item;
import linstezh.businessLogicObjects.Item.ItemInterface;
import linstezh.businessLogicObjects.Item.ItemTypes;
import net.jqwik.api.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@PropertyDefaults(tries = 50)
public class CsvItemRowGeneratorTest {
    @Provide
    Arbitrary<?> randomItemType() {
        return Arbitraries.of(ItemTypes.values());
    }

    @Provide
    Arbitrary<?> randomEvalType() {
        return Arbitraries.of(EvalResponse.values());
    }

    @Test
    void generateHeaders(){
        String[] headers = new String[]{
                "experimentName",
                "participantName",
                "sectionName",
                "position",
                "displayTimestamp",
                "type",
                "displayText",
                "affectiveValue",
                "eval_req",
                "eval_given",
                "eval_score",
                "mem_req",
                "mem_given",
                "mem_score"
        };

        assertArrayEquals(headers, CsvItemRowGenerator.generateHeaders());
    }

    @Property
    void createRowItemOnlyWithDate(@ForAll String experimentName, @ForAll String participantName, @ForAll String sectionName, @ForAll Integer pos, @ForAll Long dateSeed, @ForAll("randomItemType") ItemTypes type,  @ForAll String txt, @ForAll String val){
        Date date = new Date(dateSeed);
        ItemInterface item = mock(Item.class);
        when(item.getPosition()).thenReturn(pos);
        when(item.getDisplayDate()).thenReturn(date);
        when(item.getType()).thenReturn(type);
        when(item.getDisplayText()).thenReturn(txt);
        when(item.getAffectiveValue()).thenReturn(val);

        String[] exp = new String[]{
            experimentName,
            participantName,
            sectionName,
            Integer.toString(pos),
            date.toString(),
            type.toString(),
            txt,
            val,
            null,
            null,
            null,
            null,
            null,
            null
        };

        assertArrayEquals(exp, CsvItemRowGenerator.generateRow(experimentName, participantName, sectionName, item));
    }

    @ParameterizedTest
    @EnumSource(ItemTypes.class)
    void createRowItemOnlyWithoutDate(ItemTypes type){
        String experimentName = "expName";
        String participantName = "parName";
        String sectionName = "secName";
        int pos = 1;
        String txt = "txt";
        String val = "val";

        ItemInterface item = mock(Item.class);
        when(item.getPosition()).thenReturn(pos);
        when(item.getDisplayDate()).thenReturn(null);
        when(item.getType()).thenReturn(type);
        when(item.getDisplayText()).thenReturn(txt);
        when(item.getAffectiveValue()).thenReturn(val);

        String[] exp = new String[]{
                experimentName,
                participantName,
                sectionName,
                Integer.toString(pos),
                null,
                type.toString(),
                txt,
                val,
                null,
                null,
                null,
                null,
                null,
                null
        };

        assertArrayEquals(exp, CsvItemRowGenerator.generateRow(experimentName, participantName, sectionName, item));
    }

    @Property
    void createRowExpItemWithDate(@ForAll String experimentName, @ForAll String participantName, @ForAll String sectionName, @ForAll Integer pos, @ForAll Long dateSeed, @ForAll String txt, @ForAll String val, @ForAll("randomEvalType") EvalResponse eval, @ForAll String chunk){
        Date date = new Date(dateSeed);
        ExperimentItem item = mock(ExperimentItem.class);
        when(item.getPosition()).thenReturn(pos);
        when(item.getDisplayDate()).thenReturn(date);
        when(item.getType()).thenReturn(ItemTypes.EXPERIMENT);
        when(item.getDisplayText()).thenReturn(txt);
        when(item.getAffectiveValue()).thenReturn(val);
        when(item.getCorrectEvaluation()).thenReturn(eval);
        when(item.getMemoryChunk()).thenReturn(chunk);

        ParticipantEvalResponse evalRes = mock(ParticipantEvalResponse.class);
        when(evalRes.getProvidedEvaluation()).thenReturn(eval);
        when(evalRes.getEvalScore()).thenReturn(1);
        ParticipantMemResponse memRes = mock(ParticipantMemResponse.class);
        when(memRes.getProvidedChunk()).thenReturn(chunk);
        when(memRes.getMemorisationScore()).thenReturn(2);

        String[] exp = new String[]{
                experimentName,
                participantName,
                sectionName,
                Integer.toString(pos),
                date.toString(),
                ItemTypes.EXPERIMENT.toString(),
                txt,
                val,
                eval.toString(),
                eval.toString(),
                "1",
                chunk,
                chunk,
                "2"
        };

        assertArrayEquals(exp, CsvItemRowGenerator.generateRow(experimentName, participantName, sectionName, item, evalRes, memRes));
    }

    @Test
    void createRowExpItemWithoutDate(){
        String experimentName = "expName";
        String participantName = "parName";
        String sectionName = "secName";
        int pos = 1;
        String txt = "txt";
        String val = "val";
        ItemTypes type = ItemTypes.EXPERIMENT;


        ExperimentItem item = mock(ExperimentItem.class);
        when(item.getPosition()).thenReturn(pos);
        when(item.getDisplayDate()).thenReturn(null);
        when(item.getType()).thenReturn(type);
        when(item.getDisplayText()).thenReturn(txt);
        when(item.getAffectiveValue()).thenReturn(val);
        when(item.getCorrectEvaluation()).thenReturn(EvalResponse.YES);
        when(item.getMemoryChunk()).thenReturn("chunk");

        ParticipantEvalResponse evalRes = mock(ParticipantEvalResponse.class);
        when(evalRes.getProvidedEvaluation()).thenReturn(EvalResponse.YES);
        when(evalRes.getEvalScore()).thenReturn(1);
        ParticipantMemResponse memRes = mock(ParticipantMemResponse.class);
        when(memRes.getProvidedChunk()).thenReturn("chunk");
        when(memRes.getMemorisationScore()).thenReturn(2);

        String[] exp = new String[]{
                experimentName,
                participantName,
                sectionName,
                Integer.toString(pos),
                null,
                type.toString(),
                txt,
                val,
                "yes",
                "yes",
                "1",
                "chunk",
                "chunk",
                "2"
        };

        assertArrayEquals(exp, CsvItemRowGenerator.generateRow(experimentName, participantName, sectionName, item, evalRes, memRes));
    }

}
