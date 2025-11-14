package com.example.demo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.dto.EvenementDTO;
import com.example.demo.entities.Evenement;
import com.example.demo.repos.EvenementRepository;

@Service
public class EvenementServiceImpl implements EvenementService {

    @Autowired
    private ModelMapper modelMapper;
    
    @Autowired
    private EvenementRepository evenementRepository;

    @Override
    public Evenement convertDtoToEntity(EvenementDTO evenementDTO) {
        return modelMapper.map(evenementDTO, Evenement.class);
    }

    @Override
    public EvenementDTO convertEntityToDto(Evenement evenement) {
        return modelMapper.map(evenement, EvenementDTO.class);
    }

    @Override
    public EvenementDTO findById(Long id) {
        return convertEntityToDto(evenementRepository.getReferenceById(id));
    }

    @Override
    public List<EvenementDTO> findAll() {
        return evenementRepository.findAll().stream()
                .map(this::convertEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public EvenementDTO save(EvenementDTO evenementDTO) {
        return convertEntityToDto(evenementRepository.save(convertDtoToEntity(evenementDTO)));
    }

    @Override
    public EvenementDTO update(EvenementDTO evenementDTO) {
        return convertEntityToDto(evenementRepository.save(convertDtoToEntity(evenementDTO)));
    }

    @Override
    public void deleteById(Long id) {
        evenementRepository.deleteById(id);
    }
    
}
