package ufrn.br.provaPW.controller;

import ufrn.br.provaPW.model.camisetas;
import ufrn.br.provaPW.dto.camisetaDTO;
import ufrn.br.provaPW.service.camisetasService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import java.util.Date;
import ufrn.br.provaPW.dto.ItemCarrinho;
import ufrn.br.provaPW.dto.Avaliacao;

@Controller
public class camisetasController {

    private final camisetasService service;
    private final java.util.Map<Long, List<Avaliacao>> avaliacoes = new java.util.concurrent.ConcurrentHashMap<>();

    public camisetasController(camisetasService service) {
        this.service = service;
    }

    @jakarta.annotation.PostConstruct
    public void initReviews() {
        List<Avaliacao> list = new ArrayList<>();
        list.add(new Avaliacao("Rodrigo Santos", 5, "Caimento fantástico! O algodão é muito robusto e macio. Recomendo demais."));
        list.add(new Avaliacao("Mariana Lima", 4, "Muito confortável. Fica ótima no corpo, só achei um pouco larga (comprem o tamanho usual)."));
        avaliacoes.put(1L, list);
        
        List<Avaliacao> list2 = new ArrayList<>();
        list2.add(new Avaliacao("Pedro Davi", 5, "Estilo incrível. Perfeita para quem curte o visual streetwear. Já comprei duas!"));
        avaliacoes.put(2L, list2);
    }

    @GetMapping({"/", "/index"})
    public String index(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String tamanho,
            @RequestParam(required = false) String marca,
            Model model, HttpSession session) {
        List<camisetas> camisetasList = service.filtrarAtivos(busca, categoria, tamanho, marca);
        
        int quantidadeCarrinho = getQuantidadeCarrinho(session);
        
        model.addAttribute("quantidadeCarrinho", quantidadeCarrinho);
        model.addAttribute("camisetas", camisetasList);
        model.addAttribute("busca", busca);
        model.addAttribute("categoriaSelecionada", categoria);
        model.addAttribute("tamanhoSelecionado", tamanho);
        model.addAttribute("marcaSelecionada", marca);
        return "index";
    }

    @GetMapping("/busca")
    public String busca(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String categoria,
            Model model, HttpSession session) {
        List<camisetas> camisetasList = service.filtrarAtivos(busca, categoria, null, null);
        int quantidadeCarrinho = getQuantidadeCarrinho(session);
        model.addAttribute("quantidadeCarrinho", quantidadeCarrinho);
        model.addAttribute("camisetas", camisetasList);
        model.addAttribute("busca", busca);
        model.addAttribute("categoriaSelecionada", categoria);
        return "busca";
    }

    private int getQuantidadeCarrinho(HttpSession session) {
        List<ItemCarrinho> carrinho = (List<ItemCarrinho>) session.getAttribute("carrinho");
        if (carrinho == null) return 0;
        return carrinho.stream().mapToInt(ItemCarrinho::getQuantidade).sum();
    }

    @GetMapping("/camisetas")
    public String listarCamisetas() {
        return "redirect:/index";
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        // Questão 5: Listar todos os itens (mesmo deletados logicamente)
        List<camisetas> camisetasList = service.listarTodos();
        model.addAttribute("camisetas", camisetasList);
        return "admin"; // Questão 5
    }

    @GetMapping("/cadastro")
    public String cadastrar(Model model) {
        // Questão 6: Retornar formulário de cadastro usando DTO
        model.addAttribute("camisetaDto", new camisetaDTO());
        return "cadastro"; // Questão 6
    }

    @GetMapping("/login")
    public String login() {
        return "login"; // Retorna o nome da view login.html
    }

    @GetMapping("/editar")
    public String editar(@RequestParam Long id, Model model) {
        // Questão 7: Buscar dados no banco para preencher o formulário
        camisetas camiseta = service.buscarPorId(id);

        camisetaDTO dto = new camisetaDTO();
        dto.setId(camiseta.getId());
        dto.setNome(camiseta.getNome());
        dto.setMarca(camiseta.getMarca());
        dto.setDescricao(camiseta.getDescricao());
        dto.setPreco(camiseta.getPreco());
        dto.setTamanho(camiseta.getTamanho());
        dto.setImgUrl(camiseta.getImgUrl());
        dto.setCodigoSku(camiseta.getCodigoSku());
        
        model.addAttribute("camisetaDto", dto);
        return "editar"; // Questão 7
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("camisetaDto") camisetaDTO dto, BindingResult result, RedirectAttributes redirectAttributes, Model model) {
        // Questão 8: Validar atributos e retornar erro se necessário
        if (result.hasErrors()) {
            if (dto.getId() == null) {
                return "cadastro";
            } else {
                return "editar";
            }
        }

        camisetas camiseta;
        if (dto.getId() == null) {
            camiseta = new camisetas();
            // Questão 6 e 8: Selecionar imagem aleatória da pasta static
            List<String> imagens = Arrays.asList(
                "/images/camisa-ov1.png",
                "/images/camisa-ov2.png",
                "/images/camisa-ov3.png",
                "/images/camisa-ov4.png",
                "/images/camisa-ov5.png"
            );
            String randomImg = imagens.get(new Random().nextInt(imagens.size()));
            camiseta.setImgUrl(randomImg);
        } else {
            // Lógica para edição
            camiseta = service.buscarPorId(dto.getId());
            if (dto.getImgUrl() != null && !dto.getImgUrl().isEmpty()) {
                camiseta.setImgUrl(dto.getImgUrl());
            }
        }

        camiseta.setNome(dto.getNome());
        camiseta.setMarca(dto.getMarca());
        camiseta.setDescricao(dto.getDescricao());
        camiseta.setPreco(dto.getPreco());
        camiseta.setTamanho(dto.getTamanho());
        camiseta.setCodigoSku(dto.getCodigoSku());

        service.salvar(camiseta);
        // Questão 8 e 19: Mensagem de sucesso via RedirectAttributes
        redirectAttributes.addFlashAttribute("mensagem", "Camiseta salva com sucesso!");
        return "redirect:/admin"; // Questão 8
    }

    @GetMapping("/detalhe/{id}")
    public String detalhe(@PathVariable Long id, Model model) {
        camisetas camiseta = service.buscarPorId(id); 
        model.addAttribute("item", camiseta);
        
        List<Avaliacao> reviews = avaliacoes.getOrDefault(id, new ArrayList<>());
        double mediaEstrelas = reviews.stream().mapToInt(Avaliacao::getEstrelas).average().orElse(5.0);
        
        model.addAttribute("avaliacoes", reviews);
        model.addAttribute("mediaEstrelas", String.format(java.util.Locale.US, "%.1f", mediaEstrelas));
        return "detalhe";
    }

    @PostMapping("/detalhe/{id}/avaliar")
    public String avaliar(
            @PathVariable Long id,
            @RequestParam String autor,
            @RequestParam int estrelas,
            @RequestParam String comentario,
            RedirectAttributes redirectAttributes) {
        
        if (autor.trim().isEmpty() || comentario.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Preencha todos os campos para enviar a avaliação.");
            return "redirect:/detalhe/" + id;
        }
        
        List<Avaliacao> reviews = avaliacoes.computeIfAbsent(id, k -> new ArrayList<>());
        reviews.add(0, new Avaliacao(autor, estrelas, comentario));
        
        redirectAttributes.addFlashAttribute("mensagem", "Avaliação enviada com sucesso!");
        return "redirect:/detalhe/" + id;
    }

    @GetMapping("/deletar")
    public String deletar(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        camisetas camiseta = service.buscarPorId(id);
        // Questão 10: Soft-delete gravando data atual (Long)
        camiseta.setIsDeleted(System.currentTimeMillis()); 
        service.salvar(camiseta);
        // Questão 19: Mensagem via RedirectAttributes
        redirectAttributes.addFlashAttribute("mensagem", "Camiseta deletada com sucesso!");
        return "redirect:/index"; // Questão 10
    }

    @GetMapping("/restaurar")
    public String restaurar(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        camisetas camiseta = service.buscarPorId(id);
        // Questão 10: Restaurar (isDeleted = null)
        camiseta.setIsDeleted(null); 
        service.salvar(camiseta);
        redirectAttributes.addFlashAttribute("mensagem", "Camiseta restaurada com sucesso!");
        return "redirect:/index"; // Questão 10
    }

    @GetMapping("/adicionarCarrinho")
    public String adicionarCarrinho(
            @RequestParam Long id,
            @RequestParam(required = false) String tamanho,
            HttpSession session, RedirectAttributes redirectAttributes) {
        camisetas camiseta = service.buscarPorId(id);
        
        if (camiseta.getEstoque() != null && camiseta.getEstoque() <= 0) {
            redirectAttributes.addFlashAttribute("erro", "Lamento, o produto " + camiseta.getNome() + " está esgotado!");
            return "redirect:/index";
        }

        String tamanhoEscolhido = (tamanho != null && !tamanho.trim().isEmpty()) ? tamanho : camiseta.getTamanho();

        List<ItemCarrinho> carrinho = (List<ItemCarrinho>) session.getAttribute("carrinho");
        if (carrinho == null) {
            carrinho = new ArrayList<>();
        }
        
        ItemCarrinho itemExistente = null;
        for (ItemCarrinho item : carrinho) {
            if (item.getCamiseta().getId().equals(id) && item.getTamanhoSelecionado().equalsIgnoreCase(tamanhoEscolhido)) {
                itemExistente = item;
                break;
            }
        }
        
        if (itemExistente != null) {
            int novaQtd = itemExistente.getQuantidade() + 1;
            if (camiseta.getEstoque() != null && novaQtd > camiseta.getEstoque()) {
                redirectAttributes.addFlashAttribute("erro", "Quantidade limite em estoque atingida para este produto.");
            } else {
                itemExistente.setQuantidade(novaQtd);
            }
        } else {
            carrinho.add(new ItemCarrinho(camiseta, 1, tamanhoEscolhido));
        }
        
        session.setAttribute("carrinho", carrinho);
        redirectAttributes.addFlashAttribute("mensagem", "Produto adicionado ao carrinho!");
        return "redirect:/index";
    }

    @GetMapping("/removerCarrinho")
    public String removerCarrinho(
            @RequestParam Long id,
            @RequestParam(required = false) String tamanho,
            HttpSession session, RedirectAttributes redirectAttributes) {
        List<ItemCarrinho> carrinho = (List<ItemCarrinho>) session.getAttribute("carrinho");
        if (carrinho != null) {
            carrinho.removeIf(item -> item.getCamiseta().getId().equals(id) && 
                (tamanho == null || item.getTamanhoSelecionado().equalsIgnoreCase(tamanho)));
            session.setAttribute("carrinho", carrinho);
        }
        redirectAttributes.addFlashAttribute("mensagem", "Produto removido do carrinho.");
        return "redirect:/verCarrinho";
    }

    @GetMapping("/alterarQuantidade")
    public String alterarQuantidade(
            @RequestParam Long id,
            @RequestParam(required = false) String tamanho,
            @RequestParam Integer acao,
            HttpSession session, RedirectAttributes redirectAttributes) {
        List<ItemCarrinho> carrinho = (List<ItemCarrinho>) session.getAttribute("carrinho");
        if (carrinho != null) {
            for (ItemCarrinho item : carrinho) {
                if (item.getCamiseta().getId().equals(id) && 
                    (tamanho == null || item.getTamanhoSelecionado().equalsIgnoreCase(tamanho))) {
                    int novaQtd = item.getQuantidade() + acao;
                    if (novaQtd <= 0) {
                        carrinho.remove(item);
                        break;
                    } else if (item.getCamiseta().getEstoque() != null && novaQtd > item.getCamiseta().getEstoque()) {
                        redirectAttributes.addFlashAttribute("erro", "Quantidade limite em estoque atingida para este produto.");
                    } else {
                        item.setQuantidade(novaQtd);
                    }
                    break;
                }
            }
            session.setAttribute("carrinho", carrinho);
        }
        return "redirect:/verCarrinho";
    }

    @PostMapping("/aplicarCupom")
    public String aplicarCupom(@RequestParam String codigoCupom, HttpSession session, RedirectAttributes redirectAttributes) {
        if ("APEX10".equalsIgnoreCase(codigoCupom.trim())) {
            session.setAttribute("cupom", "APEX10");
            session.setAttribute("descontoPercent", 10);
            redirectAttributes.addFlashAttribute("mensagem", "Cupom APEX10 aplicado com sucesso (10% de desconto)!");
        } else {
            redirectAttributes.addFlashAttribute("erro", "Cupom inválido ou expirado.");
        }
        return "redirect:/verCarrinho";
    }

    @GetMapping("/verCarrinho")
    public String verCarrinho(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        List<ItemCarrinho> carrinho = (List<ItemCarrinho>) session.getAttribute("carrinho");
        if (carrinho == null || carrinho.isEmpty()) {
            redirectAttributes.addFlashAttribute("mensagem", "Não existem itens no seu carrinho de compras.");
            return "redirect:/index"; 
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemCarrinho item : carrinho) {
            subtotal = subtotal.add(item.getSubtotal());
        }

        Integer descontoPercent = (Integer) session.getAttribute("descontoPercent");
        if (descontoPercent == null) descontoPercent = 0;
        
        BigDecimal desconto = subtotal.multiply(new BigDecimal(descontoPercent)).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal total = subtotal.subtract(desconto);

        model.addAttribute("subtotal", subtotal);
        model.addAttribute("desconto", desconto);
        model.addAttribute("total", total);
        model.addAttribute("cupomAtivo", session.getAttribute("cupom"));
        return "carrinho";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        List<ItemCarrinho> carrinho = (List<ItemCarrinho>) session.getAttribute("carrinho");
        if (carrinho == null || carrinho.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Seu carrinho está vazio!");
            return "redirect:/index";
        }
        
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemCarrinho item : carrinho) {
            subtotal = subtotal.add(item.getSubtotal());
        }
        
        Integer descontoPercent = (Integer) session.getAttribute("descontoPercent");
        if (descontoPercent == null) descontoPercent = 0;
        
        BigDecimal desconto = subtotal.multiply(new BigDecimal(descontoPercent)).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal total = subtotal.subtract(desconto);
        
        model.addAttribute("total", total);
        return "checkout";
    }

    @PostMapping("/processarPagamento")
    public String processarPagamento(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam String endereco,
            @RequestParam String cep,
            @RequestParam String cidade,
            @RequestParam String metodoPagamento,
            @RequestParam(required = false) String numCartao,
            @RequestParam(required = false) String nomeCartao,
            @RequestParam(required = false) String validadeCartao,
            @RequestParam(required = false) String cvvCartao,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        List<ItemCarrinho> carrinho = (List<ItemCarrinho>) session.getAttribute("carrinho");
        if (carrinho == null || carrinho.isEmpty()) {
            return "redirect:/index";
        }
        
        // Backend validation for Credit Card
        if ("Cartão de Crédito".equals(metodoPagamento)) {
            String num = (numCartao != null) ? numCartao.replaceAll("\\s+", "") : "";
            String cvv = (cvvCartao != null) ? cvvCartao.trim() : "";
            
            if (num.length() != 16 || !num.matches("\\d+")) {
                redirectAttributes.addFlashAttribute("erro", "Número do cartão inválido. Deve possuir 16 dígitos.");
                return "redirect:/checkout";
            }
            if (cvv.length() != 3 || !cvv.matches("\\d+")) {
                redirectAttributes.addFlashAttribute("erro", "Código CVV inválido. Deve possuir 3 dígitos.");
                return "redirect:/checkout";
            }
            if (nomeCartao == null || nomeCartao.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("erro", "Nome do titular do cartão é obrigatório.");
                return "redirect:/checkout";
            }
            if (validadeCartao == null || !validadeCartao.matches("(0[1-9]|1[0-2])/\\d{2}")) {
                redirectAttributes.addFlashAttribute("erro", "Data de validade inválida. Use o formato MM/AA.");
                return "redirect:/checkout";
            }
        }
        
        // Deduct stock quantities from database
        for (ItemCarrinho item : carrinho) {
            camisetas camiseta = service.buscarPorId(item.getCamiseta().getId());
            if (camiseta.getEstoque() != null) {
                int novoEstoque = Math.max(0, camiseta.getEstoque() - item.getQuantidade());
                camiseta.setEstoque(novoEstoque);
                service.salvar(camiseta);
            }
        }
        
        redirectAttributes.addFlashAttribute("nomeCliente", nome);
        redirectAttributes.addFlashAttribute("emailCliente", email);
        redirectAttributes.addFlashAttribute("metodoPagamento", metodoPagamento);
        redirectAttributes.addFlashAttribute("itensComprados", new ArrayList<>(carrinho));
        
        session.removeAttribute("carrinho");
        session.removeAttribute("descontoPercent");
        session.removeAttribute("cupom");
        
        return "redirect:/confirmacao";
    }

    @GetMapping("/confirmacao")
    public String confirmacao() {
        return "confirmacao";
    }

    @GetMapping("/finalizarCompra")
    public String finalizarCompra(HttpSession session, RedirectAttributes redirectAttributes) {
        return "redirect:/checkout";
    }
}

    