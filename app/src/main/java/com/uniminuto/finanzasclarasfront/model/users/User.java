package com.uniminuto.finanzasclarasfront.model.users;

public class User {

    private long id;
    private String name;
    private String pinHash;

    public User() { }

    public User(String name, String pinHash) {
        this.name = name;
        this.pinHash = pinHash;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPinHash() { return pinHash; }
    public void setPinHash(String pinHash) { this.pinHash = pinHash; }
}