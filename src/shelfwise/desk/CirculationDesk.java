package shelfwise.desk;

import shelfwise.model.DeskType;

public class CirculationDesk extends AbstractDesk {
    public CirculationDesk(){
        super(DeskType.CIRCULATION); // abstract desk will handle
    }
}
