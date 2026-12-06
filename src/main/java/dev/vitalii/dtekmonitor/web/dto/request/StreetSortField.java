package dev.vitalii.dtekmonitor.web.dto.request;

public enum StreetSortField implements SortField {

    ID("id"),
    NAME("name"),
    ;

    private final String property;


    StreetSortField(String property) {
        this.property = property;
    }

    @Override
    public String property() {
        return property;
    }
}
