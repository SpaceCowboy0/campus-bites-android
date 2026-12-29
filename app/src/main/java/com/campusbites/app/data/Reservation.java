package com.campusbites.app.data;

public class Reservation {
    public final long id;
    public final String studentName;
    public final String studentId;
    public final String date;
    public final String time;
    public final int guests;
    public final String area;
    public final int tableNo;
    public final String notes;

    public Reservation(long id, String studentName, String studentId, String date, String time,
                       int guests, String area, int tableNo, String notes) {
        this.id = id;
        this.studentName = studentName;
        this.studentId = studentId;
        this.date = date;
        this.time = time;
        this.guests = guests;
        this.area = area;
        this.tableNo = tableNo;
        this.notes = notes;
    }
}
