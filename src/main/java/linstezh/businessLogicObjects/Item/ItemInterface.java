package linstezh.businessLogicObjects.Item;

import linstezh.businessLogicObjects.Section.SectionInterface;

import java.util.Date;

public interface ItemInterface extends Comparable<ItemInterface>{
        Integer getID();
        SectionInterface getSection();
        Integer getSectionID();
        ItemType getType();
        Integer getPosition();
        String getDisplayText();
        String getAffectiveValue();
        Date getDisplayDate();
        void setDisplayDate(Date date);
        int compareTo(ItemInterface other);
}
