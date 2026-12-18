package shelfwise.desk;

import shelfwise.model.DeskType;

public class ReservationDesk extends AbstractDesk 
{
    public ReservationDesk(){
        super(DeskType.RESERVATION);
    }
}
