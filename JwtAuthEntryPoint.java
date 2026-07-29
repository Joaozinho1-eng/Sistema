package com.financeiro.service;

import com.financeiro.dto.CategoryRequest;
import com.financeiro.dto.CategoryResponse;
import com.financeiro.exception.BusinessException;
import com.financeiro.exception.ResourceNotFoundException;
import com.financeiro.model.Category;
import com.financeiro.model.User;
import com.financeiro.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryResponse criar(CategoryRequest request, User user) {
        Category category = Category.builder()
                .nome(request.nome())
                .tipo(request.tipo())
                .user(user)
                .build();

        return CategoryResponse.from(categoryRepository.save(category));
    }

    public List<CategoryResponse> listar(User user) {
        return categoryRepository.findByUserId(user.getId())
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public void deletar(Long id, User user) {
        if (!categoryRepository.existsByIdAndUserId(id, user.getId())) {
            throw new ResourceNotFoundException("Categoria nao encontrada");
        }
        categoryRepository.deleteById(id);
    }

    public Category buscarPorIdEUsuario(Long id, User user) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria nao encontrada"));

        if (!category.getUser().getId().equals(user.getId())) {
            throw new BusinessException("Categoria nao pertence ao usuario logado");
        }
        return category;
    }
}
