package org.acme.service;

import java.util.List;
import java.util.UUID;

import org.acme.dto.CompraDTO;
import org.acme.dto.ItemPedidoDTO;
import org.acme.dto.PedidoDTO;
import org.acme.dto.TentativaPagamentoDTO;
import org.acme.mapper.PedidoMapper;
import org.acme.model.Boleto;
import org.acme.model.Cartao;
import org.acme.model.Pagamento;
import org.acme.model.Pedido;
import org.acme.model.Pix;
import org.acme.repository.PedidoRepository;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ComprasClienteService {

    @Inject
    PedidoService pedidos;

    @Inject
    PedidoRepository repository;

    @Inject
    PagamentoService pagamentos;

    @ConfigProperty(name = "montanhismo.checkout.frete", defaultValue = "0.00")
    Double frete;

    @Transactional
    public Pedido comprar(Long usuarioId, CompraDTO dto) {
        List<ItemPedidoDTO> itens = dto.itens().stream()
                .map(item -> new ItemPedidoDTO(null, item.mosquetaoId(), item.quantidade(), null))
                .toList();
        String codigo = UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        PedidoDTO pedido = new PedidoDTO(codigo, frete, null, usuarioId, dto.enderecoId(), itens);
        return pedidos.create(PedidoMapper.toEntity(pedido));
    }

    public List<Pedido> historico(Long usuarioId) {
        return pedidos.findByUsuarioId(usuarioId);
    }

    public Pedido consultar(Long usuarioId, Long id) {
        return exigirPedidoProprio(pedidos.findById(id), usuarioId);
    }

    @Transactional
    public Pagamento registrarTentativa(Long usuarioId, Long id, TentativaPagamentoDTO dto) {
        exigirPedidoProprio(repository.findByIdComBloqueio(id), usuarioId);
        return pagamentos.registrarTentativa(id, criarPagamento(dto));
    }

    private static Pedido exigirPedidoProprio(Pedido pedido, Long usuarioId) {
        if (pedido == null || !usuarioId.equals(pedido.getUsuario().getId())) {
            throw new NotFoundException("Pedido nao encontrado.");
        }
        return pedido;
    }

    private static Pagamento criarPagamento(TentativaPagamentoDTO dto) {
        return switch (dto.metodo()) {
            case PIX -> criarPix();
            case BOLETO -> criarBoleto();
            case CARTAO -> criarCartao(dto);
        };
    }

    private static Pix criarPix() {
        Pix pix = new Pix();
        pix.setChave(UUID.randomUUID().toString());
        pix.setQrCode("SIMULACAO-" + UUID.randomUUID());
        return pix;
    }

    private static Boleto criarBoleto() {
        Boleto boleto = new Boleto();
        boleto.setCodigoBarras("SIM-" + UUID.randomUUID());
        return boleto;
    }

    private static Cartao criarCartao(TentativaPagamentoDTO dto) {
        if (dto.bandeira() == null || dto.bandeira().isBlank() || dto.parcelas() == null) {
            throw new BadRequestException("Informe a bandeira e o numero de parcelas do cartao.");
        }
        Cartao cartao = new Cartao();
        cartao.setMarca(dto.bandeira().strip());
        cartao.setQtdParcelas(dto.parcelas());
        return cartao;
    }
}
