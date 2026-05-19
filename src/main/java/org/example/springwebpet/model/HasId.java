package org.example.springwebpet.model;

import java.io.Serializable;

public interface HasId<K extends Serializable> {

    K getId();

    void setId(K id);
}
