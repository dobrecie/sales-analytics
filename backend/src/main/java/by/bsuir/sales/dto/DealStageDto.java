package by.bsuir.sales.dto;

public record DealStageDto(
        Integer id,
        String name,
        Integer orderIndex,
        Boolean isFinal,
        Boolean isSuccess) {
}
