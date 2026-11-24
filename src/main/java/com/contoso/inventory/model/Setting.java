package com.contoso.inventory.model;

import javax.persistence.Entity;
import javax.persistence.Id;

/** Simple key/value settings table, editable by store admins. */
@Entity
public class Setting {

    @Id
    private String key;

    private String value;

    public Setting() {
    }

    public Setting(String key, String value) {
        this.key = key;
        this.value = value;
    }

    public String getKey() { return key; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
}
