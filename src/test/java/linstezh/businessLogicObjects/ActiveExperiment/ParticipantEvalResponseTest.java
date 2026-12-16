package linstezh.businessLogicObjects.ActiveExperiment;

import linstezh.businessLogicObjects.Item.ExperimentItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.params.provider.Arguments.of;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ParticipantEvalResponseTest {
    private final ExperimentItem exampleItem = createExpItemMockWithCorEval(EvalResponse.YES);
    private final Participant examplePar = new Participant("Name");
    private final EvalResponse exampleProvEval = EvalResponse.YES;
    private ParticipantEvalResponse exampleEval;

    private ExperimentItem createExpItemMockWithCorEval(EvalResponse corEval){
        ExperimentItem item = mock(ExperimentItem.class);
        when(item.getCorrectEvaluation()).thenReturn(corEval);
        return(item);
    }

    @BeforeEach
    void createExampleEval(){
        exampleEval = new ParticipantEvalResponse(exampleItem, examplePar, exampleProvEval);
    }

    @Test
    void getAndSetItem() {
        assertEquals(exampleItem, exampleEval.getItem());

        ExperimentItem exampleItem2 = createExpItemMockWithCorEval(EvalResponse.NO);
        exampleEval.setItem(exampleItem2);
        assertEquals(exampleItem2, exampleEval.getItem());
    }

    @Test
    void getAndSetParticipant() {
        assertEquals(examplePar, exampleEval.getParticipant());

        Participant examplePar2 = new Participant("name2");
        exampleEval.setParticipant(examplePar2);
        assertEquals(examplePar2, exampleEval.getParticipant());
    }

    @Test
    void getAndSetProvidedEvaluation() {
        assertEquals(exampleProvEval, exampleEval.getProvidedEvaluation());

        exampleEval.setProvidedEvaluation(EvalResponse.NO);
        assertEquals(EvalResponse.NO, exampleEval.getProvidedEvaluation());
    }

    @Test
    void getAndSetEvalScore() {
        assertNull(exampleEval.getEvalScore());

        exampleEval.setEvalScore(1);
        assertEquals(1, exampleEval.getEvalScore());
    }

    @ParameterizedTest
    @MethodSource("testCasesValidInputs")
    void calculateEvalScore(EvalResponse provEval, EvalResponse corEval, int expected){
        ExperimentItem item = createExpItemMockWithCorEval(corEval);
        ParticipantEvalResponse evalRes = new ParticipantEvalResponse(item, examplePar, provEval);
        assertEquals(expected, evalRes.calculateEvalScore());
    }

    @ValueSource
    static Stream<Arguments> testCasesValidInputs() {
        return Stream.of(
                of(EvalResponse.YES, EvalResponse.YES, 1),
                of(EvalResponse.NO, EvalResponse.NO, 1),
                of(EvalResponse.YES, EvalResponse.NO, 0),
                of(EvalResponse.NO, EvalResponse.YES, 0),
                of(EvalResponse.NULL, EvalResponse.YES, 0),
                of(EvalResponse.NULL, EvalResponse.NO, 0)
        );
    }
}
