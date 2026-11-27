package com.beebytes.BeeBytes.application.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Service
public class ArmazenamentoImagemService {

    private static final String PREFIXO_PUBLICO = "/uploads/";
    private static final String PASTA_USUARIOS = "usuarios";

    // ImageIO não lê WEBP por padrão, por isso só JPG e PNG
    private static final Map<String, String> EXTENSOES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png"
    );

    private final Path raiz;

    public ArmazenamentoImagemService(@Value("${app.upload-dir}") String uploadDir) {
        this.raiz = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    /** Salva a foto e devolve o caminho público, ex.: /uploads/usuarios/uuid.png */
    public String salvarFotoUsuario(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Arquivo vazio.");
        }

        String extensao = EXTENSOES.get(arquivo.getContentType());
        if (extensao == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie uma imagem JPG ou PNG.");
        }

        // o Content-Type vem do cliente: confirma que o conteúdo é mesmo uma imagem
        try (InputStream in = arquivo.getInputStream()) {
            if (ImageIO.read(in) == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O arquivo não é uma imagem válida.");
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não foi possível ler a imagem.");
        }

        // o nome vem de você (UUID), nunca do cliente
        String nomeArquivo = UUID.randomUUID() + extensao;

        try (InputStream in = arquivo.getInputStream()) {
            Path pasta = raiz.resolve(PASTA_USUARIOS);
            Files.createDirectories(pasta);
            Files.copy(in, pasta.resolve(nomeArquivo), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha ao salvar a imagem.");
        }

        return PREFIXO_PUBLICO + PASTA_USUARIOS + "/" + nomeArquivo;
    }

    /** Apaga um arquivo salvo anteriormente. Ignora caminhos que não sejam nossos. */
    public void remover(String caminhoPublico) {
        if (caminhoPublico == null || !caminhoPublico.startsWith(PREFIXO_PUBLICO + PASTA_USUARIOS + "/")) {
            return;
        }
        Path alvo = raiz.resolve(caminhoPublico.substring(PREFIXO_PUBLICO.length())).normalize();
        if (!alvo.startsWith(raiz)) {
            return; // proteção contra path traversal
        }
        try {
            Files.deleteIfExists(alvo);
        } catch (IOException ignored) {
            // não deve impedir a atualização do perfil
        }
    }
}
