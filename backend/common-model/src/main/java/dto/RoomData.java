package dto;


/** Данные Room; связи представлены ID, без JPA-прокси. */
public class RoomData {
    public Integer roomId;
    public Integer categoryId;
    public String roomNumber;
    public boolean isAvailable;
}
