
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.Promocao;
import com.rede.rede_restaurantes.repository.PromocaoRepository;
import com.rede.rede_restaurantes.repository.PedidoPromocaoRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/**
 * Service responsável pelo gerenciamento das promoções da rede de restaurantes.
 *
 * Permite consultar, cadastrar, atualizar e excluir promoções,
 * aplicando validações relacionadas ao tipo de desconto, valor,
 * período de validade e vínculos com pedidos.
 */
@Service
public class PromocaoService {

    // Repositório responsável pelas operações de persistência das promoções.
    private final PromocaoRepository promocaoRepository;

    // Repositório utilizado para verificar se uma promoção está vinculada a pedidos.
    private final PedidoPromocaoRepository pedidoPromocaoRepository;

    /**
     * Inicializa o service com os repositórios necessários.
     *
     * @param promocaoRepository repositório de promoções.
     * @param pedidoPromocaoRepository repositório de associações entre pedidos e promoções.
     */
    public PromocaoService(
            PromocaoRepository promocaoRepository,
            PedidoPromocaoRepository pedidoPromocaoRepository) {

        this.promocaoRepository = promocaoRepository;
        this.pedidoPromocaoRepository = pedidoPromocaoRepository;
    }

    /**
     * Lista todas as promoções cadastradas no sistema.
     *
     * @return lista completa de promoções.
     */
    public List<Promocao> listarTodas() {
        return promocaoRepository.findAll();
    }

    /**
     * Lista somente as promoções que estão marcadas como ativas.
     *
     * @return lista de promoções ativas.
     */
    public List<Promocao> listarAtivas() {
        return promocaoRepository.findByAtivoTrue();
    }

    /**
     * Busca uma promoção pelo seu identificador.
     *
     * @param id identificador da promoção.
     * @return promoção encontrada.
     * @throws EntityNotFoundException caso a promoção não exista.
     */
    public Promocao buscarPorId(Long id) {

        // Busca a promoção pelo ID e lança uma exceção caso não seja encontrada.
        return promocaoRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Promoção não encontrada"));
    }

    /**
     * Pesquisa promoções pelo nome, permitindo correspondências parciais
     * e ignorando diferenças entre letras maiúsculas e minúsculas.
     *
     * @param nome nome ou parte do nome da promoção.
     * @return lista de promoções correspondentes à pesquisa.
     */
    public List<Promocao> buscarPorNome(String nome) {
        return promocaoRepository.findByNomeContainingIgnoreCase(nome);
    }

    /**
     * Cadastra uma nova promoção ou atualiza uma promoção existente.
     *
     * Valida o tipo e o valor do desconto, as datas de vigência
     * e o campo de ativação. Também impede alterações em promoções
     * que já estejam vinculadas a pedidos.
     *
     * @param promocao dados da promoção que será salva.
     * @return promoção persistida no banco de dados.
     * @throws EntityNotFoundException caso a promoção informada para atualização não exista.
     * @throws IllegalArgumentException caso alguma regra de validação seja violada.
     */
    @Transactional
    public Promocao salvar(Promocao promocao) {

        // Quando existe um ID, significa que a operação pretende atualizar uma promoção.
        if (promocao.getId() != null) {

            // Confirma que a promoção informada existe no banco de dados.
            buscarPorId(promocao.getId());

            // Verifica se a promoção já está associada a algum pedido.
            boolean vinculada = pedidoPromocaoRepository
                    .existsByPromocaoId(promocao.getId());

            // Impede alterações em promoções que já foram utilizadas em pedidos.
            if (vinculada) {
                throw new IllegalArgumentException(
                        "Não é possível alterar uma promoção vinculada a um pedido");
            }
        }

        // Verifica se o tipo de desconto foi informado.
        if (promocao.getTipoDesconto() == null) {
            throw new IllegalArgumentException(
                    "O tipo de desconto é obrigatório");
        }

        // Remove espaços extras e padroniza o tipo de desconto em letras maiúsculas.
        String tipo = promocao.getTipoDesconto()
                .trim()
                .toUpperCase(Locale.ROOT);

        // Aceita somente os tipos de desconto percentual ou fixo.
        if (!tipo.equals("PERCENTUAL") && !tipo.equals("FIXO")) {
            throw new IllegalArgumentException(
                    "Tipo de desconto inválido. Utilize PERCENTUAL ou FIXO");
        }

        // Armazena o tipo de desconto já padronizado.
        promocao.setTipoDesconto(tipo);

        // Verifica se o valor do desconto foi informado e se é maior que zero.
        if (promocao.getValorDesconto() == null
                || promocao.getValorDesconto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "O valor do desconto deve ser maior que zero");
        }

        // Impede que um desconto percentual ultrapasse 100%.
        if (tipo.equals("PERCENTUAL")
                && promocao.getValorDesconto()
                .compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException(
                    "O desconto percentual não pode ultrapassar 100%");
        }

        // Verifica se as datas de início e fim da promoção foram informadas.
        if (promocao.getDataInicio() == null
                || promocao.getDataFim() == null) {
            throw new IllegalArgumentException(
                    "As datas de início e fim são obrigatórias");
        }

        // Garante que a data de encerramento seja posterior à data de início.
        if (!promocao.getDataFim().isAfter(promocao.getDataInicio())) {
            throw new IllegalArgumentException(
                    "A data de fim deve ser posterior à data de início");
        }

        // Verifica se o estado de ativação da promoção foi informado.
        if (promocao.getAtivo() == null) {
            throw new IllegalArgumentException(
                    "O campo ativo é obrigatório");
        }

        // Persiste a promoção após a conclusão de todas as validações.
        return promocaoRepository.save(promocao);
    }

    /**
     * Exclui uma promoção pelo identificador.
     *
     * A exclusão somente é permitida quando a promoção não está
     * vinculada a nenhum pedido.
     *
     * @param id identificador da promoção que será excluída.
     * @throws EntityNotFoundException caso a promoção não exista.
     * @throws IllegalArgumentException caso a promoção esteja vinculada a um pedido.
     */
    @Transactional
    public void excluir(Long id) {

        // Busca a promoção e verifica sua existência antes da exclusão.
        Promocao promocao = buscarPorId(id);

        // Verifica se existem pedidos associados à promoção.
        boolean vinculada = pedidoPromocaoRepository
                .existsByPromocaoId(id);

        // Impede a exclusão para preservar os vínculos existentes com pedidos.
        if (vinculada) {
            throw new IllegalArgumentException(
                    "Não é possível excluir uma promoção vinculada a um pedido");
        }

        // Remove a promoção do banco de dados.
        promocaoRepository.delete(promocao);
    }
}
