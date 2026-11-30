package br.com.fatarelli.logitrack.carga;

import br.com.fatarelli.logitrack.carga.dto.AtualizarStatusRequest;
import br.com.fatarelli.logitrack.carga.dto.CargaResponse;
import br.com.fatarelli.logitrack.carga.dto.EventoResponse;
import br.com.fatarelli.logitrack.carga.dto.NovaCargaRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cargas")
@Tag(name = "Cargas")
public class CargaController {

    private final CargaService service;

    public CargaController(CargaService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Cadastra uma carga nova (começa como AGUARDANDO_COLETA)")
    public ResponseEntity<CargaResponse> cadastrar(@RequestBody @Valid NovaCargaRequest dados) {
        CargaResponse criada = service.cadastrar(dados);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{codigo}")
                .buildAndExpand(criada.codigo())
                .toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @GetMapping
    @Operation(summary = "Lista cargas, com filtro opcional por status e transportadora")
    public Page<CargaResponse> listar(@RequestParam(required = false) StatusCarga status,
                                      @RequestParam(required = false) String transportadora,
                                      @PageableDefault(size = 20, sort = "previsaoEntrega",
                                              direction = Sort.Direction.ASC) Pageable pageable) {
        return service.listar(status, transportadora, pageable);
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Busca uma carga pelo código (ex: LT-00001)")
    public CargaResponse buscar(@PathVariable String codigo) {
        return service.buscarPorCodigo(codigo);
    }

    @PatchMapping("/{codigo}/status")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra uma movimentação da carga (gera um evento no histórico)")
    public EventoResponse atualizarStatus(@PathVariable String codigo,
                                          @RequestBody @Valid AtualizarStatusRequest dados) {
        return service.atualizarStatus(codigo, dados);
    }

    @GetMapping("/{codigo}/eventos")
    @Operation(summary = "Histórico de rastreio da carga, do mais antigo pro mais novo")
    public List<EventoResponse> historico(@PathVariable String codigo) {
        return service.historico(codigo);
    }
}
