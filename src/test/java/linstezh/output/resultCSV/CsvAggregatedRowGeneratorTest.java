package linstezh.output.resultCSV;

import javafx.beans.DefaultProperty;
import linstezh.businessLogicObjects.ActiveExperiment.EvalResponse;
import linstezh.businessLogicObjects.ActiveExperiment.ParticipantEvalResponse;
import linstezh.businessLogicObjects.ActiveExperiment.ParticipantMemResponse;
import linstezh.businessLogicObjects.Item.ExperimentItem;
import linstezh.businessLogicObjects.Item.Item;
import linstezh.businessLogicObjects.Item.ItemInterface;
import linstezh.businessLogicObjects.Item.ItemTypes;
import linstezh.businessLogicObjects.Section.Section;
import linstezh.businessLogicObjects.Section.SectionInterface;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.apache.commons.collections4.FluentIterable.of;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@PropertyDefaults(tries = 50)
public class CsvAggregatedRowGeneratorTest{
    SectionInterface exSection = mock(Section.class);
    List<ItemInterface> exItems;
    List<ParticipantEvalResponse> exEvalRes;
    List<ParticipantMemResponse> exMemRes;

    @Property
    void extractDisplayTextsTest(@ForAll List<@StringLength() String> displayTexts) {
        exItems = new ArrayList<>();
        for(String displayText : displayTexts){
            ItemInterface item = mock(Item.class);
            when(item.getDisplayText()).thenReturn(displayText);
            exItems.add(item);
        }

        assertEquals(displayTexts, CsvAggregatedRowGenerator.extractDisplayTexts(exItems));
    }

    @Property
    void extractAffectiveValuesTest(@ForAll List<@StringLength() String> affValues) {
        exItems = new ArrayList<>();
        for(String val : affValues){
            ItemInterface item = mock(Item.class);
            when(item.getAffectiveValue()).thenReturn(val);
            exItems.add(item);
        }

        assertEquals(affValues, CsvAggregatedRowGenerator.extractAffectiveValues(exItems));
    }

    @Property
    void extractCorrectEvaluations(@ForAll("randomEvalPairs") List<Tuple.Tuple2<ItemTypes, EvalResponse>> evalResponses) {
        exItems = new ArrayList<>();
        List<EvalResponse> expResponses = new ArrayList<>();
        for(Tuple.Tuple2<ItemTypes, EvalResponse> pair : evalResponses){
            Item item = mock(Item.class);
            ItemTypes type = pair.get1();
            EvalResponse eval = pair.get2();
            when(item.getType()).thenReturn(type);

            if(type == ItemTypes.EXPERIMENT){
                ExperimentItem expItem = new ExperimentItem(0, item, "chunk", eval);
                exItems.add(expItem);
                expResponses.add(eval);
            }else{
                exItems.add(item);
            }
        }
        assertEquals(expResponses, CsvAggregatedRowGenerator.extractCorrectEvaluations(exItems));
    }

    @Provide
    Arbitrary<List<Tuple.Tuple2<ItemTypes, EvalResponse>>> randomEvalPairs() {
        Arbitrary<ItemTypes> first = Arbitraries.of(ItemTypes.class);
        Arbitrary<EvalResponse> second = Arbitraries.of(EvalResponse.class);

        return Combinators.combine(first, second)
                .as(Tuple::of)
                .list();
    }

    @Property
    void extractProvidedEvaluations(@ForAll List<EvalResponse> evals) {
        exEvalRes = new ArrayList<>();
        for(EvalResponse eval : evals){
            ParticipantEvalResponse res = mock(ParticipantEvalResponse.class);
            when(res.getProvidedEvaluation()).thenReturn(eval);
            exEvalRes.add(res);
        }

        assertEquals(evals, CsvAggregatedRowGenerator.extractProvidedEvaluations(exEvalRes));
    }

    @Property
    void calculateEvaluationsScore(@ForAll List<@IntRange(min = 0, max = 1) Integer> scores) {
        exEvalRes = new ArrayList<>();
        int sum = 0;
        for(int s : scores){
            ParticipantEvalResponse res = mock(ParticipantEvalResponse.class);
            when(res.getEvalScore()).thenReturn(s);
            exEvalRes.add(res);
            sum += s;
        }

        assertEquals(sum, CsvAggregatedRowGenerator.calculateEvaluationsScore(exEvalRes));
    }

    @Property
    void extractCorrectMemoryChunks(@ForAll("randomMemPairs") List<Tuple.Tuple2<ItemTypes, String>> memResponses) {
        exItems = new ArrayList<>();
        List<String> expChunks = new ArrayList<>();
        for(Tuple.Tuple2<ItemTypes, String> pair : memResponses){
            Item item = mock(Item.class);
            ItemTypes type = pair.get1();
            String chunk = pair.get2();
            when(item.getType()).thenReturn(type);

            if(type == ItemTypes.EXPERIMENT){
                ExperimentItem expItem = new ExperimentItem(0, item, chunk, EvalResponse.YES);
                exItems.add(expItem);
                expChunks.add(chunk);
            }else{
                exItems.add(item);
            }
        }

        assertEquals(expChunks, CsvAggregatedRowGenerator.extractCorrectMemoryChunks(exItems));
    }

    @Provide
    Arbitrary<List<Tuple.Tuple2<ItemTypes, String>>> randomMemPairs() {
        Arbitrary<ItemTypes> first = Arbitraries.of(ItemTypes.class);
        Arbitrary<String> second = Arbitraries.strings().alpha().ofMinLength(0).ofMaxLength(30);

        return Combinators.combine(first, second)
                .as(Tuple::of)
                .list();
    }

    @Property
    void extractProvidedMemoryChunks(@ForAll List<@StringLength(max = 30) String> chunks) {
        exMemRes = new ArrayList<>();
        for(String chunk : chunks){
            ParticipantMemResponse res = mock(ParticipantMemResponse.class);
            when(res.getProvidedChunk()).thenReturn(chunk);
            exMemRes.add(res);
        }

        assertEquals(chunks, CsvAggregatedRowGenerator.extractProvidedMemoryChunks(exMemRes));
    }

    @Property
    void calculateMemoryScore(@ForAll List<@IntRange(max = 2) Integer> scores) {
        exMemRes = new ArrayList<>();
        int sum = 0;
        for(int s : scores){
            ParticipantMemResponse res = mock(ParticipantMemResponse.class);
            when(res.getMemorisationScore()).thenReturn(s);
            exMemRes.add(res);
            sum += s;
        }

        assertEquals(sum, CsvAggregatedRowGenerator.calculateMemoryScore(exMemRes));
    }
}
