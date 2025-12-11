package com.alexander.curso.spring.boot.webapp.springboot_web.service;

import com.alexander.curso.spring.boot.webapp.springboot_web.dto.MovimientoDTO;
import com.alexander.curso.spring.boot.webapp.springboot_web.dto.SocioDTO;

import java.util.List;

public interface MovimientoService
{
    public MovimientoDTO guardar(MovimientoDTO movimientoDTO);
    public List<MovimientoDTO> listarIngresos();
    public List<MovimientoDTO> listarEgresos();
}
