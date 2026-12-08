package com.jarec.park;

import java.util.Objects;

/**
 * Represents the layout data for a single park tile extracted from JSON.
 * Configured as a POJO for seamless GSON reflection compatibility.
 */
public class TileData {
    private String id;
    private ROTATION rot;
    private float friction = 0.4f;
    private boolean sticky;

    // No-arg constructor required by GSON reflection
    public TileData() {
    }

    public TileData(String id, ROTATION rot) {
        this.id = id;
        this.rot = rot;
        this.friction = "sticky".equalsIgnoreCase(id) ? 0.95f : 0.4f;
        this.sticky = "sticky".equalsIgnoreCase(id);
    }

    public TileData(String id, ROTATION rot, float friction) {
        this.id = id;
        this.rot = rot;
        this.friction = Math.max(0f, friction);
        this.sticky = this.friction >= 0.85f;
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

    public float getFriction() {
        return friction;
    }

    public void setFriction(float friction) {
        this.friction = Math.max(0f, friction);
        this.sticky = this.friction >= 0.85f;
    }

    public boolean isSticky() {
        return sticky;
    }

    public void setSticky(boolean sticky) {
        this.sticky = sticky;
        if (sticky && friction < 0.85f) {
            friction = 0.95f;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TileData tileData = (TileData) o;
        return Objects.equals(id, tileData.id)
                && Objects.equals(rot, tileData.rot)
                && Float.compare(tileData.friction, friction) == 0
                && sticky == tileData.sticky;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, rot, friction, sticky);
    }

    @Override
    public String toString() {
        return "TileData{" +
                "id='" + id + '\'' +
                ", rot='" + rot + '\'' +
                ", friction=" + friction +
                ", sticky=" + sticky +
                '}';
    }
}