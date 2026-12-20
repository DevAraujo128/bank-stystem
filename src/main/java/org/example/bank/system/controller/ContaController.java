package org.example.bank.system.controller;


import org.example.bank.system.dto.*;
import org.example.bank.system.model.*;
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

    // Listar Contas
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

    // Criar Conta Corrente
    @PostMapping("/correntes")
    public ResponseEntity<ContaResponse> criarContaCorrente(
            @RequestBody ContaCorrenteRequest request
    ){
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

    // Criar Conta Poupança
    @PostMapping("/poupancas")
    public ResponseEntity<ContaResponse> criarContaPoupanca(
            @RequestBody ContaPoupancaRequest request
    ){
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

    // Realizar Deposito
    @PostMapping("/{numero}/depositos")
    public ResponseEntity<ContaResponse> realizarDeposito(
            @PathVariable Long numero,
            @RequestBody DepositoRequest request
    ) {
        Conta conta = banco.buscarContaPorNumero(numero);

        if(conta == null) {
            return ResponseEntity.notFound().build();
        }

        banco.realizarDeposito(numero, request.valor());

        ContaResponse resposta = new ContaResponse(
                conta.getNumero(),
                conta.getTitular().getNome(),
                conta.getSaldo()
        );

        return ResponseEntity.ok(resposta);

    }

    // Realizar Saque
    @PostMapping("/{numero}/saques")
    public ResponseEntity<ContaResponse> realizarSaque(
            @PathVariable Long numero,
            @RequestBody SaqueRequest request
    ) {
        Conta conta = banco.buscarContaPorNumero(numero);

        if(conta == null) {
            return ResponseEntity.notFound().build();
        }

        banco.realizarSaque(numero, request.valor());

        ContaResponse resposta = new ContaResponse(
                conta.getNumero(),
                conta.getTitular().getNome(),
                conta.getSaldo()
        );

        return ResponseEntity.ok(resposta);
    }

    // Realizar Transferencia
    @PostMapping("/transferencias")
    public ResponseEntity<List<ContaResponse>> realizarTransferencia(
            @RequestBody TransferenciaRequest request
    ) {
        if (request.numeroContaOrigem() == null
                || request.numeroContaDestino() == null) {
            return ResponseEntity.badRequest().build();
        }

        Conta origem = banco.buscarContaPorNumero(request.numeroContaOrigem());
        Conta destino = banco.buscarContaPorNumero(request.numeroContaDestino());

        if(origem == null || destino == null) {
            return ResponseEntity.notFound().build();
        }

        banco.realizarTransferencia(
                request.numeroContaOrigem(),
                request.numeroContaDestino(),
                request.valor()
        );

        List<ContaResponse> respostas = List.of(
                new ContaResponse(
                        origem.getNumero(),
                        origem.getTitular().getNome(),
                        origem.getSaldo()
                ),

                new ContaResponse(
                        destino.getNumero(),
                        destino.getTitular().getNome(),
                        destino.getSaldo()
                )
        );

        return ResponseEntity.ok(respostas);
    }

    @GetMapping("/{numero}/transacoes")
    public ResponseEntity<List<TransacaoResponse>> listarTransacoes(
            @PathVariable Long numero
    ){
      Conta conta = banco.buscarContaPorNumero(numero);

      if (conta == null) {
          return ResponseEntity.notFound().build();
      }

      List<TransacaoResponse> respostas = new ArrayList<>();

      for (Transacao transacao : conta.getTransacoes()) {
          respostas.add(new TransacaoResponse(
                  transacao.getTipo(),
                  transacao.getValor(),
                  transacao.getData(),
                  transacao.isExecutada()
          ));

      }
      return ResponseEntity.ok(respostas);
    }

    @PostMapping("/{numero}/rendimentos")
    public ResponseEntity<ContaResponse> aplicarRendimento(
            @PathVariable Long numero
    ){
        Conta conta = banco.buscarContaPorNumero(numero);

        if(conta == null) {
            return ResponseEntity.notFound().build();
        }

        banco.realizarRendimento(numero);

        ContaResponse resposta = new ContaResponse(
                conta.getNumero(),
                conta.getTitular().getNome(),
                conta.getSaldo()
        );

        return ResponseEntity.ok(resposta);
    }
}
