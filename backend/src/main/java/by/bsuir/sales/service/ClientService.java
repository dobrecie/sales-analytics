package by.bsuir.sales.service;

import by.bsuir.sales.dto.ClientDto;
import by.bsuir.sales.dto.ClientRequest;
import by.bsuir.sales.entity.Client;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.exception.NotFoundException;
import by.bsuir.sales.repository.ClientRepository;
import by.bsuir.sales.repository.DealRepository;
import by.bsuir.sales.repository.ManagerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final ManagerRepository managerRepository;
    private final DealRepository dealRepository;

    @Transactional(readOnly = true)
    public List<ClientDto> getAll() {
        return clientRepository.findAllWithDetails().stream().map(Mappers::toDto).toList();
    }

    @Transactional
    public ClientDto create(ClientRequest request) {
        Client client = new Client();
        apply(client, request);
        return Mappers.toDto(clientRepository.save(client));
    }

    @Transactional
    public ClientDto update(Integer id, ClientRequest request) {
        Client client = load(id);
        apply(client, request);
        return Mappers.toDto(clientRepository.save(client));
    }

    @Transactional
    public void delete(Integer id) {
        Client client = load(id);
        if (dealRepository.existsByClientId(id)) {
            throw BusinessException.conflict("Нельзя удалить клиента, по которому есть сделки");
        }
        clientRepository.delete(client);
    }

    private void apply(Client client, ClientRequest request) {
        String unp = request.unp() == null || request.unp().isBlank() ? null : request.unp().trim();
        if (unp != null) {
            boolean duplicate = client.getId() == null
                    ? clientRepository.existsByUnp(unp)
                    : clientRepository.existsByUnpAndIdNot(unp, client.getId());
            if (duplicate) {
                throw BusinessException.conflict("Клиент с УНП " + unp + " уже существует", "unp");
            }
        }
        client.setName(request.name().trim());
        client.setUnp(unp);
        client.setContactInfo(request.contactInfo() == null || request.contactInfo().isBlank()
                ? null : request.contactInfo().trim());
        client.setManager(request.managerId() == null ? null
                : managerRepository.findById(request.managerId())
                    .orElseThrow(() -> new NotFoundException("Менеджер не найден")));
    }

    private Client load(Integer id) {
        return clientRepository.findById(id).orElseThrow(() -> new NotFoundException("Клиент не найден"));
    }
}
