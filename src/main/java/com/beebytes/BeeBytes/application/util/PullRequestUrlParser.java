package com.beebytes.BeeBytes.application.util;

import com.beebytes.BeeBytes.domain.model.valueobject.PullRequestRef;
import com.beebytes.BeeBytes.interfaces.exception.UrlPullRequestInvalidaException;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* valida a URL e extrai Proprietário, Repositório e Número do PR. */
public final class PullRequestUrlParser {

    private static final Pattern PADRAO = Pattern.compile(
            "^https://github\\.com/([A-Za-z0-9-]{1,39})/([A-Za-z0-9._-]{1,100})/pull/(\\d{1,9})(?:[/?#].*)?$");

    // link do repositório da tarefa (aceita .git e subcaminhos como /tree/main)
    private static final Pattern PADRAO_REPOSITORIO = Pattern.compile(
            "^https://github\\.com/([A-Za-z0-9-]{1,39})/([A-Za-z0-9._-]{1,100}?)(?:\\.git)?(?:[/?#].*)?$");

    private PullRequestUrlParser() {
    }

    public static PullRequestRef extrair(String url) {
        if (url == null) {
            throw new UrlPullRequestInvalidaException();
        }
        Matcher m = PADRAO.matcher(url.trim());
        if (!m.matches()) {
            throw new UrlPullRequestInvalidaException();
        }
        String repositorio = m.group(2);
        if (repositorio.equals(".") || repositorio.equals("..")) { // evita path traversal na API do GitHub
            throw new UrlPullRequestInvalidaException();
        }
        int numero = Integer.parseInt(m.group(3));
        if (numero == 0) {
            throw new UrlPullRequestInvalidaException();
        }
        return new PullRequestRef(m.group(1), repositorio, numero);
    }

    public static String canonica(PullRequestRef ref) {
        return "https://github.com/" + ref.owner() + "/" + ref.repositorio() + "/pull/" + ref.numero();
    }


    public static boolean pertenceAoRepositorio(String linkRepositorio, PullRequestRef ref) {
        if (linkRepositorio == null || linkRepositorio.isBlank()) {
            return true;
        }
        Matcher m = PADRAO_REPOSITORIO.matcher(linkRepositorio.trim());
        if (!m.matches()) {
            return true;
        }
        return m.group(1).equalsIgnoreCase(ref.owner()) && m.group(2).equalsIgnoreCase(ref.repositorio());
    }
}