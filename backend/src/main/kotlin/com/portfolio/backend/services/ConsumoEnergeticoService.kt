package com.portfolio.backend.services

import com.portfolio.backend.dtos.ConsumoEnergeticoRequest
import com.portfolio.backend.dtos.ConsumoEnergeticoResponse
import com.portfolio.backend.exceptions.BusinessException
import com.portfolio.backend.exceptions.NotFoundException
import com.portfolio.backend.models.entities.ConsumoEnergetico
import com.portfolio.backend.repositories.ConsumoEnergeticoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ConsumoEnergeticoService(
    private val consumoRepository: ConsumoEnergeticoRepository,
    private val plataformaService: PlataformaService
) {

    fun listar(): List<ConsumoEnergeticoResponse> =
        consumoRepository.findAll().map { it.toResponse() }

    fun listarPorPlataforma(plataformaId: Long): List<ConsumoEnergeticoResponse> =
        consumoRepository.findByPlataformaIdOrderByDataDesc(plataformaId).map { it.toResponse() }

    fun buscar(id: Long): ConsumoEnergeticoResponse =
        findEntity(id).toResponse()

    @Transactional
    fun criar(request: ConsumoEnergeticoRequest): ConsumoEnergeticoResponse {
        val plataforma = plataformaService.findEntity(request.plataformaId)
        if (consumoRepository.existsByPlataformaIdAndData(request.plataformaId, request.data)) {
            throw BusinessException("Ja existe consumo energetico para esta plataforma nesta data.")
        }

        return consumoRepository.save(
            ConsumoEnergetico(
                plataforma = plataforma,
                data = request.data,
                mwhConsumidos = request.mwhConsumidos,
                fonteEnergia = request.fonteEnergia,
                observacoes = request.observacoes
            )
        ).toResponse()
    }

    @Transactional
    fun atualizar(id: Long, request: ConsumoEnergeticoRequest): ConsumoEnergeticoResponse {
        val consumo = findEntity(id)
        val plataforma = plataformaService.findEntity(request.plataformaId)
        if (consumoRepository.existsByPlataformaIdAndDataAndIdNot(request.plataformaId, request.data, id)) {
            throw BusinessException("Ja existe consumo energetico para esta plataforma nesta data.")
        }

        consumo.plataforma = plataforma
        consumo.data = request.data
        consumo.mwhConsumidos = request.mwhConsumidos
        consumo.fonteEnergia = request.fonteEnergia
        consumo.observacoes = request.observacoes
        return consumoRepository.save(consumo).toResponse()
    }

    @Transactional
    fun deletar(id: Long) {
        consumoRepository.delete(findEntity(id))
    }

    fun findEntity(id: Long): ConsumoEnergetico =
        consumoRepository.findById(id).orElseThrow { NotFoundException("Consumo energetico nao encontrado.") }
}
