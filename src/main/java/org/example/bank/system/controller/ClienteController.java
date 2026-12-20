package org.example.bank.system.controller;

import org.example.bank.system.dto.ClienteRequest;
import org.example.bank.system.model.Cliente;
import org.example.bank.system.services.Banco;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
    private final Banco banco;

    public ClienteController(Banco banco) {
        this.banco = banco;
    }

    // Buscar por CPF
    @GetMapping("/{cpf}")
    public ResponseEntity<Cliente> buscarPorCpf(@PathVariable String cpf) {
        Cliente cliente = banco.buscarClientePorCpf(cpf);

        if (cliente == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(cliente);

    }

    // Listar Clientes
    @GetMapping
    public List<Cliente> listarClientes() {
        return banco.listarClientes();
    }

    // Cadastrar um Cliente
    @PostMapping
    public ResponseEntity<Cliente> cadastrarCliente(
            @RequestBody ClienteRequest resquest
    ){
        Cliente cliente = new Cliente(
                resquest.id(),
                resquest.nome(),
                resquest.cpf(),
                resquest.email()
        );

        banco.cadastrarCliente(cliente);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cliente);
    }
}
