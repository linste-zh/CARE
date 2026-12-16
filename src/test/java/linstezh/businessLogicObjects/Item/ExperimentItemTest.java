package linstezh.businessLogicObjects.Item;

import linstezh.businessLogicObjects.ActiveExperiment.EvalResponse;
import linstezh.businessLogicObjects.Section.Section;
import net.jqwik.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;

@PropertyDefaults(tries = 20)
public class ExperimentItemTest {
    private final Item exBaseItem = new Item(1, mock(Section.class), ItemTypes.EXPERIMENT, 1, "txt", "val");
    private ExperimentItem exExpItem;

    @BeforeEach
    void createExExpItem(){
        exExpItem = new ExperimentItem(2, exBaseItem, "chunk", EvalResponse.YES);
    }

    @Property(tries = 1000)
    void createInitialisedItem(@ForAll Integer id, @ForAll String chunk, @ForAll("randomEval") EvalResponse eval){
        ExperimentItem expItem = new ExperimentItem(id, exBaseItem, chunk, eval);
        assertEquals(id, expItem.getID());
        assertEquals(exBaseItem.getSection(), expItem.getSection());
        assertEquals(exBaseItem.getType(), expItem.getType());
        assertEquals(exBaseItem.getPosition(), expItem.getPosition());
        assertEquals(exBaseItem.getDisplayText(), expItem.getDisplayText());
        assertEquals(exBaseItem.getAffectiveValue(), expItem.getAffectiveValue());
        assertNull(expItem.getDisplayDate());
        assertEquals(chunk, expItem.getMemoryChunk());
        assertEquals(eval, expItem.getCorrectEvaluation());
    }

    @Provide
    Arbitrary<?> randomEval() {
        return Arbitraries.of(EvalResponse.values());
    }


    @Property
    void getAndSetId(@ForAll Integer id) {
        createExExpItem();
        exExpItem.setID(id);
        assertEquals(id, exExpItem.getID());
    }

    @Property
    void getAndSetBaseItemId(@ForAll Integer id) {
        createExExpItem();
        exExpItem.setBaseItemID(id);
        assertEquals(id, exExpItem.getBaseItemID());
    }

    @Property
    void getAndSetMemoryChunk(@ForAll String val) {
        createExExpItem();
        exExpItem.setMemoryChunk(val);
        assertEquals(val, exExpItem.getMemoryChunk());
    }

    @ParameterizedTest
    @EnumSource(EvalResponse.class)
    void getAndSetCorrectEvaluation(EvalResponse eval) {
        createExExpItem();
        exExpItem.setCorrectEvaluation(eval);
        assertEquals(eval, exExpItem.getCorrectEvaluation());
    }
}
