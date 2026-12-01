package com.gastromatch.dto;

import java.util.List;

import com.gastromatch.entity.Restaurante;

/** Restaurante no diretório e no mapa: endereço e coordenadas, sem o CNPJ. */
public record RestauranteResumoResponse(
        Integer id,
        String nome,
        String bio,
        String imagem,
        Integer numero,
        String rua,
        String cep,
        String bairro,
        String cidade,
        String estado,
        Double latitude,
        Double longitude,
        List<ChefResumoResponse> chefs
) {
    public static RestauranteResumoResponse de(Restaurante r) {
        return de(r, null, List.of());
    }

    public static RestauranteResumoResponse de(Restaurante r, String imagem) {
        return de(r, imagem, List.of());
    }

    public static RestauranteResumoResponse de(Restaurante r, String imagem, List<ChefResumoResponse> chefs) {
        return new RestauranteResumoResponse(
                r.getId(), r.getNome(), r.getBio(), imagem, r.getNumero(), r.getRua(), r.getCep(),
                r.getBairro(), r.getCidade(), r.getEstado(), r.getLatitude(), r.getLongitude(), chefs);
    }
}
