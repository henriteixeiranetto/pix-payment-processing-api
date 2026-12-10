package io.github.henriteixeiranetto.cobrancas.pix;

import io.github.henriteixeiranetto.cobrancas.shared.domain.RegraDeNegocioException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Identificador de um Pix, gerado pelo PSP do pagador: a letra E, o ISPB do pagador (8 dígitos), a data e
 * hora em UTC (aaaaMMddHHmm) e 11 caracteres alfanuméricos. Cada pagamento recebido deve ser processado
 * uma única vez por endToEndId.
 */
public record EndToEndId(String valor) {

    private static final Pattern FORMATO = Pattern.compile("E\\d{8}(\\d{12})[a-zA-Z0-9]{11}");
    // sem STRICT, 30/02 viraria 28/02 em vez de ser recusado
    private static final DateTimeFormatter DATA_HORA =
            DateTimeFormatter.ofPattern("uuuuMMddHHmm").withResolverStyle(ResolverStyle.STRICT);

    public EndToEndId {
        if (valor == null || !formatoValido(valor)) {
            throw new RegraDeNegocioException("endToEndId", "O endToEndId deve ter 32 caracteres: a letra E, "
                    + "o ISPB do pagador, a data e hora (aaaaMMddHHmm) e 11 caracteres alfanuméricos.");
        }
    }

    private static boolean formatoValido(String valor) {
        Matcher partes = FORMATO.matcher(valor);
        if (!partes.matches()) {
            return false;
        }
        try {
            LocalDateTime.parse(partes.group(1), DATA_HORA);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    @Override
    public String toString() {
        return valor;
    }
}
