package by.bsuir.sales.service;

import by.bsuir.sales.dto.ClientDto;
import by.bsuir.sales.dto.DealDto;
import by.bsuir.sales.dto.DealStageDto;
import by.bsuir.sales.dto.KpiTypeDto;
import by.bsuir.sales.dto.ManagerDto;
import by.bsuir.sales.entity.Client;
import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.entity.DealStage;
import by.bsuir.sales.entity.KpiType;
import by.bsuir.sales.entity.Manager;

/**
 * Преобразование сущностей в DTO. Вызывается внутри транзакции,
 * когда нужные связи уже загружены (JOIN FETCH).
 */
public final class Mappers {

    private Mappers() {
    }

    public static String managerName(Manager manager) {
        if (manager == null) {
            return null;
        }
        return manager.getUser() != null ? manager.getUser().getFullName() : "Менеджер #" + manager.getId();
    }

    public static DealDto toDto(Deal deal) {
        DealStage stage = deal.getStage();
        return new DealDto(
                deal.getId(),
                deal.getName(),
                deal.getClient().getId(),
                deal.getClient().getName(),
                deal.getManager().getId(),
                managerName(deal.getManager()),
                deal.getAmount(),
                stage.getId(),
                stage.getName(),
                stage.getOrderIndex(),
                stage.getIsFinal(),
                stage.getIsSuccess(),
                deal.getCreatedDate(),
                deal.getClosedDate());
    }

    public static DealStageDto toDto(DealStage stage) {
        return new DealStageDto(stage.getId(), stage.getName(), stage.getOrderIndex(),
                stage.getIsFinal(), stage.getIsSuccess());
    }

    public static KpiTypeDto toDto(KpiType type) {
        return new KpiTypeDto(type.getId(), type.getCode(), type.getName(),
                KpiCalculator.SUPPORTED_CODES.contains(type.getCode()));
    }

    public static ClientDto toDto(Client client) {
        Manager manager = client.getManager();
        return new ClientDto(client.getId(), client.getName(), client.getUnp(), client.getContactInfo(),
                manager != null ? manager.getId() : null, managerName(manager));
    }

    public static ManagerDto toDto(Manager manager) {
        var user = manager.getUser();
        var department = manager.getDepartment();
        return new ManagerDto(
                manager.getId(),
                user != null ? user.getId() : null,
                user != null ? user.getLogin() : null,
                managerName(manager),
                department != null ? department.getId() : null,
                department != null ? department.getName() : null,
                manager.getPosition(),
                manager.getHireDate(),
                manager.getIsActive(),
                user != null ? user.getIsActive() : null);
    }
}
