package com.jarec.park;

import java.util.Objects;

/**
 * Represents the layout data for a single park tile extracted from JSON.
 * Configured as a POJO for seamless GSON reflection compatibility.
 */
public class TileData {
    private String id;
    private ROTATION rot;

    // No-arg constructor required by GSON reflection
    public TileData() {
    }

    public TileData(String id, ROTATION rot) {
        this.id = id;
        this.rot = rot;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ROTATION getRot() {
        return rot;
    }

    public void setRot(ROTATION rot) {
        this.rot = rot;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TileData tileData = (TileData) o;
        return Objects.equals(id, tileData.id) && Objects.equals(rot, tileData.rot);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, rot);
    }

    @Override
    public String toString() {
        return "TileData{" +
                "id='" + id + '\'' +
                ", rot='" + rot + '\'' +
                '}';
    }
}