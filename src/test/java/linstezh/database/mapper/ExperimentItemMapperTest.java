package linstezh.database.mapper;

import linstezh.businessLogicObjects.ActiveExperiment.EvalResponse;
import linstezh.businessLogicObjects.Item.ExperimentItem;
import linstezh.businessLogicObjects.Item.Item;
import linstezh.businessLogicObjects.Item.ItemTypes;
import linstezh.businessLogicObjects.Section.Section;
import linstezh.database.dbo.ExperimentItemDBO;
import linstezh.database.dbo.ItemDBO;
import linstezh.exceptions.MapperForeignKeyMismatch;
import net.jqwik.api.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@PropertyDefaults(tries = 500)
public class ExperimentItemMapperTest {
    Item mockItem = mock(Item.class);
    ItemDBO mockItemDBO = mock(ItemDBO.class);

    @Property
    void toDBO(@ForAll Integer id, @ForAll String chunk, @ForAll("randomEval") EvalResponse eval){
        when(mockItem.getID()).thenReturn(1);
        when(mockItemDBO.getID()).thenReturn(1);

        ExperimentItem expItem = new ExperimentItem(id, mockItem, chunk, eval);
        ExperimentItemDBO expItemDBO = ExperimentItemMapper.toDBO(expItem, mockItemDBO);

        assertEquals(id, expItemDBO.getID());
        assertEquals(mockItemDBO, expItemDBO.getBaseItem());
        assertEquals(chunk, expItemDBO.getMemoryChunk());
        assertEquals(eval.toString(), expItemDBO.getCorrectEvaluation());
    }

    @Provide
    Arbitrary<?> randomEval() {
        return Arbitraries.of(EvalResponse.values());
    }

    @Property
    void fromDBO(@ForAll Integer id, @ForAll Integer baseId, @ForAll String chunk, @ForAll("randomEvalString") String eval){
        Item baseItem = new Item(baseId, mock(Section.class), ItemTypes.EXPERIMENT, 1, "text", "value");
        when(mockItemDBO.getID()).thenReturn(baseId);
        ExperimentItemDBO expItemDBO = new ExperimentItemDBO(id, mockItemDBO, chunk, eval);

        ExperimentItem expItem = ExperimentItemMapper.fromDBO(expItemDBO, baseItem);

        assertEquals(id, expItem.getID());
        assertEquals(baseItem.getSection(), expItem.getSection());
        assertEquals(baseItem.getType(), expItem.getType());
        assertEquals(baseItem.getPosition(), expItem.getPosition());
        assertEquals(baseItem.getDisplayText(), expItem.getDisplayText());
        assertEquals(baseItem.getAffectiveValue(), expItem.getAffectiveValue());
        assertNull(expItem.getDisplayDate());
        assertEquals(chunk, expItem.getMemoryChunk());
        assertEquals(eval, expItem.getCorrectEvaluation().toString());
    }

    @Provide
    Arbitrary<?> randomEvalString() {
        return Arbitraries.of("yes", "no");
    }

    @Test
    void toDBO_IdMismatch() {
        when(mockItem.getID()).thenReturn(1);
        when(mockItemDBO.getID()).thenReturn(2);

        ExperimentItem expItem = new ExperimentItem(1, mockItem, "chunk", EvalResponse.YES);
        assertThrows(MapperForeignKeyMismatch.class, () -> ExperimentItemMapper.toDBO(expItem, mockItemDBO));
    }

    @Test
    void fromDBO_IdMismatch() {
        when(mockItem.getID()).thenReturn(1);
        when(mockItemDBO.getID()).thenReturn(2);

        ExperimentItemDBO expItemDBO = new ExperimentItemDBO(1, mockItemDBO, "chunk", "yes");

        assertThrows(MapperForeignKeyMismatch.class, () -> ExperimentItemMapper.fromDBO(expItemDBO, mockItem));
    }
}
