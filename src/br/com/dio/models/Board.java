package br.com.dio.models;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import static br.com.dio.models.GameStatusEnum.COMPLETE;
import static br.com.dio.models.GameStatusEnum.INCOMPLETE;
import static br.com.dio.models.GameStatusEnum.NON_STARTED;

public class Board {

    private final List<List<Space>> spaceList;

    public Board(List<List<Space>> spaceList) {
        this.spaceList = spaceList;
    }

    public List<List<Space>> getSpaceList() {
        return spaceList;
    }

    public GameStatusEnum getStatus() {
        if (spaceList.stream().flatMap(Collection::stream).noneMatch(s -> !s.isFixed() && Objects.nonNull(s.getActual()))) {
            return NON_STARTED;
        }
        return spaceList.stream().flatMap(Collection::stream).anyMatch((s -> Objects.isNull(s.getActual()))) ? INCOMPLETE : COMPLETE;
    }

    public boolean hasErrors() {
        if (getStatus() == NON_STARTED)
            return false;
        return spaceList.stream().flatMap(Collection::stream).anyMatch(s -> Objects.nonNull(s.getActual()) && !s.getActual().equals(s.getExpected()));
    }

    public boolean changeValue(final int col, final int row, final int value) {
        var space = spaceList.get(col).get(row);
        if (space.isFixed())
            return false;
        space.setActual(value);
        return true;
    }

    public boolean clearValue(final int col, final int row) {
        var space = spaceList.get(col).get(row);
        if (space.isFixed())
            return false;
        space.clearSpace();
        return (true);
    }

    public void reset() {
        spaceList.forEach(c -> c.forEach(Space::clearSpace));
    }

    public boolean gameIsFinished() {
        return !hasErrors() && getStatus() == COMPLETE;
    }
}
