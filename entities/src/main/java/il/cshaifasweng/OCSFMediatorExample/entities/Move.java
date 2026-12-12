package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public class Move implements Serializable {
    private static final long serialVersionUID = 1L;
    public final int cell;

    public Move(int cell) {
        this.cell = cell;
    }
}
