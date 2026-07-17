package ufrn.br.provaPW.service;

import org.springframework.stereotype.Service;
import ufrn.br.provaPW.exception.RecursoNaoEncontradoException;
import ufrn.br.provaPW.model.camisetas;
import ufrn.br.provaPW.repository.camisetasRepository;

import java.util.List;

@Service
public class camisetasService {

    private final camisetasRepository repository;

    public camisetasService(camisetasRepository repository) {
        this.repository = repository;
    }

    public List<camisetas> listarAtivos() {
        return repository.findByIsDeletedNull();
    }

    public List<camisetas> filtrarAtivos(String busca, String categoria, String tamanho, String marca) {
        List<camisetas> ativos = new java.util.ArrayList<>(repository.findByIsDeletedNull());
        
        if (categoria != null && !categoria.trim().isEmpty()) {
            String cat = categoria.toLowerCase().trim();
            if ("basica".equals(cat)) {
                ativos.removeIf(c -> !(c.getNome().toLowerCase().contains("pima") || c.getNome().toLowerCase().contains("basic") || c.getDescricao().toLowerCase().contains("clássica")));
            } else if ("oversized".equals(cat)) {
                ativos.removeIf(c -> !c.getNome().toLowerCase().contains("oversized"));
            } else if ("estampada".equals(cat)) {
                ativos.removeIf(c -> !(c.getNome().toLowerCase().contains("estampada") || c.getNome().toLowerCase().contains("wash")));
            } else if ("manga".equals(cat)) {
                ativos.removeIf(c -> !c.getNome().toLowerCase().contains("manga"));
            } else if ("gola".equals(cat)) {
                ativos.removeIf(c -> !c.getDescricao().toLowerCase().contains("gola"));
            } else if ("pima".equals(cat)) {
                ativos.removeIf(c -> !c.getNome().toLowerCase().contains("pima"));
            } else if ("esportiva".equals(cat)) {
                ativos.removeIf(c -> !c.getDescricao().toLowerCase().contains("esportiva"));
            }
        }

        if (busca != null && !busca.trim().isEmpty()) {
            String b = busca.toLowerCase().trim();
            ativos.removeIf(c -> !(
                (c.getNome() != null && c.getNome().toLowerCase().contains(b)) || 
                (c.getDescricao() != null && c.getDescricao().toLowerCase().contains(b))
            ));
        }
        
        if (tamanho != null && !tamanho.trim().isEmpty()) {
            ativos.removeIf(c -> !tamanho.equalsIgnoreCase(c.getTamanho()));
        }
        
        if (marca != null && !marca.trim().isEmpty()) {
            ativos.removeIf(c -> !marca.equalsIgnoreCase(c.getMarca()));
        }
        
        return ativos;
    }

    public List<camisetas> listarTodos() {
        return repository.findAll();
    }

    public camisetas buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Camiseta com ID " + id + " não encontrada no sistema."));
    }

    public camisetas salvar(camisetas camiseta) {
        return repository.save(camiseta);
    }
}
