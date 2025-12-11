package com.alexander.curso.spring.boot.webapp.springboot_web.service.Impl;

import com.alexander.curso.spring.boot.webapp.springboot_web.dto.MovimientoDTO;
import com.alexander.curso.spring.boot.webapp.springboot_web.entity.MovimientoEntity;
import com.alexander.curso.spring.boot.webapp.springboot_web.mapper.MovimientoMapper;
import com.alexander.curso.spring.boot.webapp.springboot_web.repository.MovimientoRepository;
import com.alexander.curso.spring.boot.webapp.springboot_web.service.MovimientoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovimientoImpl implements MovimientoService
{
    @Autowired
    MovimientoMapper movimientoMapper;

    @Autowired
    MovimientoRepository movimientoRepository;


    @Override
    public MovimientoDTO guardar(MovimientoDTO movimientoDTO)
    {
        MovimientoEntity movimientoEntity=movimientoMapper.MovimientoDTOAMovimientoEntity(movimientoDTO);
        MovimientoEntity savedEntity=movimientoRepository.save(movimientoEntity);

        return movimientoMapper.MovimientoEntityAMovimientoDTO(savedEntity);
    }

    public List<MovimientoDTO> listarIngresos()
    {
        //creo la lista le agregos dos campos para que me muestre visualmente el nombre y apellido sinn tener que ir a la base dew datos
        return movimientoRepository.findByTipo("Ingreso").stream().map(s->{
            MovimientoDTO movimiento=new MovimientoDTO();
            movimiento.setIdsocio(s.getSocio().getIdsocio());
            movimiento.setNombreSocio(s.getSocio().getNombresocio());
            movimiento.setApellidoPaternoSocio(s.getSocio().getApellidopaternosocio());
            movimiento.setTipo(s.getTipo());
            movimiento.setDescripcion(s.getDescripcion());
            movimiento.setMonto(s.getMonto());
            movimiento.setFecha(s.getFecha());
            return movimiento;
        }).toList();
    }

    public List<MovimientoDTO> listarEgresos()
    {
        return movimientoRepository.findByTipo("Egreso").stream().map(s->{
            MovimientoDTO movimiento=new MovimientoDTO();
            movimiento.setIdsocio(s.getSocio().getIdsocio());
            movimiento.setNombreSocio(s.getSocio().getNombresocio());
            movimiento.setApellidoPaternoSocio(s.getSocio().getApellidopaternosocio());
            movimiento.setTipo(s.getTipo());
            movimiento.setDescripcion(s.getDescripcion());
            movimiento.setMonto(s.getMonto());
            movimiento.setFecha(s.getFecha());
            return movimiento;
        }).toList();
    }
}
