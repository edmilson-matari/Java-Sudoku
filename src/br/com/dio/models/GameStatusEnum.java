package br.com.dio.models;

public enum GameStatusEnum {
    NON_STARTED("Not started"),
    INCOMPLETE ("Incomplete game"),
    COMPLETE("Game completed");

    private String label;
    GameStatusEnum(final String label) {
        this.label = label;
    }
    public String getLabel() {
        return label;
    }
}
