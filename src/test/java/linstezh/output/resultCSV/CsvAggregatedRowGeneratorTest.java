package linstezh.output.resultCSV;

import linstezh.businessLogicObjects.ActiveExperiment.EvalType;
import linstezh.businessLogicObjects.ActiveExperiment.ParticipantEvalResponse;
import linstezh.businessLogicObjects.ActiveExperiment.ParticipantMemResponse;
import linstezh.businessLogicObjects.Item.ExperimentItem;
import linstezh.businessLogicObjects.Item.Item;
import linstezh.businessLogicObjects.Item.ItemInterface;
import linstezh.businessLogicObjects.Item.ItemType;
import linstezh.businessLogicObjects.Section.Section;
import linstezh.businessLogicObjects.Section.SectionInterface;
import linstezh.businessLogicObjects.Section.SectionType;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@PropertyDefaults(tries = 50)
public class CsvAggregatedRowGeneratorTest{
    List<ItemInterface> exItems;
    List<ParticipantEvalResponse> exEvalRes;
    List<ParticipantMemResponse> exMemRes;

    @Test
    void generateHeaders(){
        String[] headers = new String[]{
            "experimentName",
            "participantName",
            "sectionName",
            "position",
            "type",
            "displayTexts",
            "affectiveValues",
            "evals_req",
            "evals_given",
            "evals_maxScore",
            "evals_totalScore",
            "mems_req",
            "mems_given",
            "mem_maxScore",
            "mem_totalScore"
        };

        assertArrayEquals(headers, CsvAggregatedRowGenerator.generateHeaders());
    }

    @Test
    void generateRow(){
        String experimentName = "expName";
        String participantName = "parName";


        List<String> displayTexts = new ArrayList<>(List.of("text1", "text2", "text3", "text4", "text5"));
        List<String> affectiveValues = new ArrayList<>(List.of("val1", "val2", "val3", "val4", "val5"));
        List<ItemType> types = new ArrayList<>(List.of(ItemType.INFORMATION, ItemType.EXPERIMENT, ItemType.DISTRACTOR_IMG, ItemType.EXPERIMENT, ItemType.DISTRACTOR_TXT));
        List<EvalType> evals = new ArrayList<>(List.of(EvalType.YES, EvalType.NO));
        List<String> mems = new ArrayList<>(List.of("chunk1", "chunk2"));

        List<ItemInterface> sectionItems = new ArrayList<>();
        List<ParticipantEvalResponse> evalRes = new ArrayList<>();
        List<ParticipantMemResponse> memRes = new ArrayList<>();
        int x = 0;
        for(int i = 0; i < types.size(); i++){
            Item item = mock(Item.class);
            when(item.getType()).thenReturn(types.get(i));
            when(item.getDisplayText()).thenReturn(displayTexts.get(i));
            when(item.getAffectiveValue()).thenReturn(affectiveValues.get(i));
            if(types.get(i) == ItemType.EXPERIMENT){
                ParticipantMemResponse mem = mock(ParticipantMemResponse.class);
                when(mem.getProvidedChunk()).thenReturn(mems.get(x));
                when(mem.getMemorisationScore()).thenReturn(2);
                memRes.add(mem);

                ParticipantEvalResponse eval = mock(ParticipantEvalResponse.class);
                when(eval.getProvidedEvaluation()).thenReturn(evals.get(x));
                when(eval.getEvalScore()).thenReturn(1);
                evalRes.add(eval);

                ExperimentItem expItem = new ExperimentItem(x, item, mems.get(x), evals.get(x));
                sectionItems.add(expItem);

                x++;
            }else{
                sectionItems.add(item);
            }
        }


        SectionInterface section = mock(Section.class);
        when(section.getName()).thenReturn("secName");
        when(section.getPosition()).thenReturn(1);
        when(section.getType()).thenReturn(SectionType.EXPERIMENT);
        when(section.maxEvalScore()).thenReturn(2);
        when(section.maxMemoryScore()).thenReturn(4);
        when(section.getItems()).thenReturn(sectionItems);



        String[] expRow = new String[]{
                experimentName,
                participantName,
                "secName",
                "1",
               "EXPERIMENT",
                displayTexts.toString(),
                affectiveValues.toString(),
                evals.stream().map(EvalType::toString).toList().toString(),
                evals.stream().map(EvalType::toString).toList().toString(),
                "2",
                "2",
                mems.toString(),
                mems.toString(),
                "4",
                "4"
        };

        assertArrayEquals(expRow, CsvAggregatedRowGenerator.generateRow(
                experimentName,
                participantName,
                section,
                evalRes,
                memRes
        ));
    }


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
    void extractCorrectEvaluations(@ForAll("randomEvalPairs") List<Tuple.Tuple2<ItemType, EvalType>> evalResponses) {
        exItems = new ArrayList<>();
        List<EvalType> expResponses = new ArrayList<>();
        for(Tuple.Tuple2<ItemType, EvalType> pair : evalResponses){
            Item item = mock(Item.class);
            ItemType type = pair.get1();
            EvalType eval = pair.get2();
            when(item.getType()).thenReturn(type);

            if(type == ItemType.EXPERIMENT){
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
    Arbitrary<List<Tuple.Tuple2<ItemType, EvalType>>> randomEvalPairs() {
        Arbitrary<ItemType> first = Arbitraries.of(ItemType.class);
        Arbitrary<EvalType> second = Arbitraries.of(EvalType.class);

        return Combinators.combine(first, second)
                .as(Tuple::of)
                .list();
    }

    @Property
    void extractProvidedEvaluations(@ForAll List<EvalType> evals) {
        exEvalRes = new ArrayList<>();
        for(EvalType eval : evals){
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
    void extractCorrectMemoryChunks(@ForAll("randomMemPairs") List<Tuple.Tuple2<ItemType, String>> memResponses) {
        exItems = new ArrayList<>();
        List<String> expChunks = new ArrayList<>();
        for(Tuple.Tuple2<ItemType, String> pair : memResponses){
            Item item = mock(Item.class);
            ItemType type = pair.get1();
            String chunk = pair.get2();
            when(item.getType()).thenReturn(type);

            if(type == ItemType.EXPERIMENT){
                ExperimentItem expItem = new ExperimentItem(0, item, chunk, EvalType.YES);
                exItems.add(expItem);
                expChunks.add(chunk);
            }else{
                exItems.add(item);
            }
        }

        assertEquals(expChunks, CsvAggregatedRowGenerator.extractCorrectMemoryChunks(exItems));
    }

    @Provide
    Arbitrary<List<Tuple.Tuple2<ItemType, String>>> randomMemPairs() {
        Arbitrary<ItemType> first = Arbitraries.of(ItemType.class);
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
