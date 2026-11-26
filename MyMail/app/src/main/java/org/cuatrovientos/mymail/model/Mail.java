package org.cuatrovientos.mymail.model;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

public class Mail extends RealmObject {
    @PrimaryKey
    private int id;
    private String Subject;
    private String Message;
    private String SenderName;
    private String color;

    // Realm necesita un constructor público sin parámetros
    public Mail() {
    }

    public Mail(String subject, String message, String senderName) {
        this.Subject = subject;
        this.Message = message;
        this.SenderName = senderName;
        this.color = Util.getRandomColor();
    }

    public Mail(int id, String subject, String message, String senderName, String color) {
        this.id = id;
        this.Subject = subject;
        this.Message = message;
        this.SenderName = senderName;
        this.color = color;
    }
    public int getId() {
        return id;
    }
    public String getSubject() {
        return Subject;
    }

    public void setSubject(String subject) {
        Subject = subject;
    }

    public String getMessage() {
        return Message;
    }

    public void setMessage(String message) {
        Message = message;
    }

    public String getSenderName() {
        return SenderName;
    }

    public void setSenderName(String senderName) {
        SenderName = senderName;
    }

    public String getColor() {
        return color;
    }
}
