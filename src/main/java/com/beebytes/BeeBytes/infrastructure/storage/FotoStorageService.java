package com.beebytes.BeeBytes.infrastructure.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;

@Service
public class FotoStorageService {

    private static final String PASTA_USUARIOS = "beebytes/usuarios";
    private static final Set<String> TIPOS_PERMITIDOS = Set.of("image/jpeg", "image/png");

    private final Cloudinary cloudinary;

    public FotoStorageService(@Value("${cloudinary.url}") String url) {
        this.cloudinary = new Cloudinary(url);
    }

    // mantém o uso atual da foto de perfil
    public String enviar(MultipartFile arquivo) {
        return enviar(arquivo, PASTA_USUARIOS);
    }

    public String enviar(MultipartFile arquivo, String pasta) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Arquivo vazio.");
        }
        if (!TIPOS_PERMITIDOS.contains(arquivo.getContentType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie uma imagem JPG ou PNG.");
        }

        // confirma que o conteúdo é mesmo uma imagem
        try (InputStream in = arquivo.getInputStream()) {
            if (ImageIO.read(in) == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O arquivo não é uma imagem válida.");
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não foi possível ler a imagem.");
        }

        try {
            Map<?, ?> resultado = cloudinary.uploader().upload(
                    arquivo.getBytes(),
                    ObjectUtils.asMap("folder", pasta)
            );
            return (String) resultado.get("secure_url");
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha ao enviar a imagem.");
        }
    }
}