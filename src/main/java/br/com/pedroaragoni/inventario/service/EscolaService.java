package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.Escola;
import br.com.pedroaragoni.inventario.repository.EscolaRepository;
import br.com.pedroaragoni.inventario.exception.RegistroInativoException;
import org.springframework.stereotype.Service;

@Service
public class EscolaService {

    private final EscolaRepository escolaRepository;

    public EscolaService(EscolaRepository escolaRepository) {
        this.escolaRepository = escolaRepository;
    }

    // Temporariamente utiliza o Dorival como escola padrão.
    // Futuramente será obtida pelo usuário autenticado.
    public Escola obterEscolaAtual() {

        Escola escola = escolaRepository.findByCodigo("DORIVAL")
                .orElseThrow(() -> new IllegalStateException(
                        "Escola não encontrada"));

        if (!escola.isAtivo()) {
            throw new RegistroInativoException(
                    "A escola está inativa");
        }

        return escola;
    }
}