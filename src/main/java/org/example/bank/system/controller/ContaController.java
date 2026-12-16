package org.example.bank.system.controller;


import org.example.bank.system.dto.ContaCorrenteRequest;
import org.example.bank.system.dto.ContaPoupancaRequest;
import org.example.bank.system.dto.ContaResponse;
import org.example.bank.system.model.Cliente;
import org.example.bank.system.model.Conta;
import org.example.bank.system.model.ContaCorrente;
import org.example.bank.system.model.ContaPoupanca;
import org.example.bank.system.services.Banco;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/contas")
public class ContaController {

    private final Banco banco;

    public ContaController(Banco banco) {
        this.banco = banco;
    }

    @GetMapping
    public List<ContaResponse> listarContas() {
        List<ContaResponse> respostas = new ArrayList<>();

        for(Conta conta : banco.listarContas()) {
            respostas.add(new ContaResponse(
                    conta.getNumero(),
                    conta.getTitular().getNome(),
                    conta.getSaldo()
            ));
        }

        return respostas;
    }

    @PostMapping("/correntes")
    public ResponseEntity<ContaResponse> criarContaCorrente(@RequestBody ContaCorrenteRequest request) {
        Cliente titular = banco.buscarClientePorCpf(request.cpfTitular());

        if(titular == null) {
            return ResponseEntity.notFound().build();
        }

        ContaCorrente conta = new ContaCorrente(
                request.numero(),
                titular,
                request.limite()
        );

        banco.cadastrarConta(conta);

        ContaResponse resposta = new ContaResponse(
                conta.getNumero(),
                titular.getNome(),
                conta.getSaldo()
        );


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }

    @PostMapping("/poupancas")
    public ResponseEntity<ContaResponse> criarContaPoupanca(@RequestBody ContaPoupancaRequest request) {
        Cliente titular = banco.buscarClientePorCpf(request.cpfTitular());

        if(titular == null) {
            return ResponseEntity.notFound().build();
        }

        ContaPoupanca conta = new ContaPoupanca(
                request.numero(),
                titular,
                request.rendimento()
        );

        banco.cadastrarConta(conta);

        ContaResponse resposta = new ContaResponse(
                conta.getNumero(),
                titular.getNome(),
                conta.getSaldo()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }

}
