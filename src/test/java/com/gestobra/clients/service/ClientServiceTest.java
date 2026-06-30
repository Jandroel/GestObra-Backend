package com.gestobra.clients.service;

import com.gestobra.clients.dto.ClientRequest;
import com.gestobra.clients.dto.ClientStatusUpdateRequest;
import com.gestobra.clients.entity.Client;
import com.gestobra.clients.enums.ClientStatus;
import com.gestobra.clients.repository.ClientRepository;
import com.gestobra.common.exception.ConflictException;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.projects.repository.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    ClientRepository clientRepository;

    @Mock
    ProjectRepository projectRepository;

    @Mock
    ProjectWorkerRepository projectWorkerRepository;

    @InjectMocks
    ClientService clientService;

    @Test
    void shouldCreateValidClient() {
        ClientRequest request = request("20123456781");
        when(clientRepository.existsByDocumentNumberIgnoreCase("20123456781")).thenReturn(false);
        when(clientRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = clientService.create(request);

        assertThat(response.name()).isEqualTo("Constructora Demo");
        assertThat(response.status()).isEqualTo(ClientStatus.ACTIVE);
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    void shouldBlockDuplicatedDocument() {
        ClientRequest request = request("20123456781");
        when(clientRepository.existsByDocumentNumberIgnoreCase("20123456781")).thenReturn(true);

        assertThatThrownBy(() -> clientService.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Client document number is already registered");
    }

    @Test
    void shouldChangeStatus() {
        UUID id = UUID.randomUUID();
        Client client = new Client();
        client.setId(id);
        client.setName("Constructora Demo");
        client.setStatus(ClientStatus.ACTIVE);
        when(clientRepository.findById(id)).thenReturn(Optional.of(client));
        when(clientRepository.save(client)).thenReturn(client);

        var response = clientService.updateStatus(id, new ClientStatusUpdateRequest(ClientStatus.INACTIVE));

        assertThat(response.status()).isEqualTo(ClientStatus.INACTIVE);
    }

    private ClientRequest request(String documentNumber) {
        return new ClientRequest(
                "Constructora Demo",
                documentNumber,
                "client@demo.demo",
                "+51 900 000 000",
                "Demo address",
                "Demo contact",
                ClientStatus.ACTIVE
        );
    }
}
