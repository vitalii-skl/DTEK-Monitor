package dev.vitalii.dtekmonitor.web.dto.response;

public record BuildingOutageDto(
        String number,
        OutageDetailDto detail
) {
}
