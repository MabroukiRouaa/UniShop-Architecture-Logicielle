package tn.unishop.dto;

public record ErreurDTO(
        int status,
        String erreur,
        String message
) {

}
