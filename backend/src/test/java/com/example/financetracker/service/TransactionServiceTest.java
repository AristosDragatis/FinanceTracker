package com.example.financetracker.service;

import com.example.financetracker.domain.AppUser;
import com.example.financetracker.domain.Category;
import com.example.financetracker.domain.Transaction;
import com.example.financetracker.exception.ForbiddenException;
import com.example.financetracker.exception.NotFoundException;
import com.example.financetracker.repository.AppUserRepository;
import com.example.financetracker.repository.CategoryRepository;
import com.example.financetracker.repository.TransactionRepository;
import com.example.financetracker.service.strategy.TransactionFilterFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionFilterFactory transactionFilterFactory;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void deleteTransaction_NotOwner_ThrowsForbiddenException() {
        // GIVEN
        AppUser owner = new AppUser();
        AppUser otherUser = new AppUser();
        owner.setId(1L);
        owner.setName("owner");
        otherUser.setId(2L);
        otherUser.setName("otherUser");
        Transaction transaction = new Transaction();
        transaction.setId(10L);
        transaction.setUser(owner);

        when(appUserRepository.findByName(otherUser.getName())).thenReturn(Optional.of(otherUser));
        when(transactionRepository.findById(transaction.getId())).thenReturn(Optional.of(transaction));

        // WHEN & THEN
        ForbiddenException exception = assertThrows(ForbiddenException.class,
                () -> transactionService.deleteTransaction(transaction.getId(), otherUser.getName()));

        assertEquals("No permission to delete this transaction!", exception.getMessage());
        // VERIFY
        verify(transactionRepository, never()).delete(any(Transaction.class));
    }

    @Test
    void deleteTransaction_UserNotFound_ThrowsNotFoundException() {
        // GIVEN
        String username = "unknownUser";
        Long transactionId = 10L;

        when(appUserRepository.findByName(username)).thenReturn(Optional.empty());

        // WHEN & THEN
        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> transactionService.deleteTransaction(transactionId, username));

        assertEquals("User not found!", exception.getMessage());

        // VERIFY
        verify(transactionRepository, never()).delete(any(Transaction.class));
    }

    @Test
    void deleteTransaction_TransactionNotFound_ThrowsNotFoundException() {
        //GIVEN
        AppUser user = new AppUser();
        user.setName("existingUser");
        Long transactionId = 10L;

        when(appUserRepository.findByName(user.getName())).thenReturn(Optional.of(user));
        when(transactionRepository.findById(transactionId)).thenReturn(Optional.empty());

        // WHEN & THEN
        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> transactionService.deleteTransaction(transactionId, user.getName()));

        assertEquals("Transaction not found!", exception.getMessage());

        // VERIFY
        verify(transactionRepository, never()).delete(any(Transaction.class));
    }

    @Test
    void deleteTransaction_Success() {
        // GIVEN
        AppUser owner = new AppUser();
        owner.setName("owner");
        owner.setId(1L);
        Transaction transaction = new Transaction();
        transaction.setId(10L);
        transaction.setUser(owner);

        when(appUserRepository.findByName(owner.getName())).thenReturn(Optional.of(owner));
        when(transactionRepository.findById(transaction.getId())).thenReturn(Optional.of(transaction));

        // WHEN
        transactionService.deleteTransaction(transaction.getId(), owner.getName());

        // VERIFY
        verify(transactionRepository, times(1)).delete(transaction);
    }

    @Test
    void updateTransaction_NotOwner_ThrowsForbiddenException() {
        // GIVEN
        AppUser owner = new AppUser();
        owner.setName("owner");
        owner.setId(1L);
        AppUser otherUser = new AppUser();
        otherUser.setName("otherUser");
        otherUser.setId(2L);
        Transaction transaction = new Transaction();
        transaction.setId(10L);
        transaction.setUser(owner);
        String newCategoryName = "Food";
        BigDecimal newAmount = new BigDecimal("50.00");
        String newDescription = "Lunch";

        when(appUserRepository.findByName(otherUser.getName())).thenReturn(Optional.of(otherUser));
        when(transactionRepository.findById(transaction.getId())).thenReturn(Optional.of(transaction));

        // WHEN & THEN
        ForbiddenException exception = assertThrows(ForbiddenException.class,
                () -> transactionService.updateTransaction(transaction.getId(), newAmount, newCategoryName, newDescription, otherUser.getName()));

        assertEquals("No permission to update this transaction!", exception.getMessage());
        // VERIFY
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void updateTransaction_UserNotFound_ThrowsNotFoundException() {
        // GIVEN
        String username = "unknownUser";
        Long transactionId = 10L;
        BigDecimal newAmount = new BigDecimal("50.00");
        String newCategoryName = "Food";
        String newDescription = "Lunch";


        when(appUserRepository.findByName(username)).thenReturn(Optional.empty());

        // WHEN & THEN
        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> transactionService.updateTransaction(transactionId, newAmount, newCategoryName, newDescription, username));
        assertEquals("User not found!", exception.getMessage());

        // VERIFY
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void updateTransaction_TransactionNotFound_ThrowsNotFoundException() {
        // GIVEN
        AppUser user = new AppUser();
        user.setName("existingUser");
        Long transactionId = 10L;
        BigDecimal newAmount = new BigDecimal("50.00");
        String newCategoryName = "Food";
        String newDescription = "Lunch";

        when(appUserRepository.findByName(user.getName())).thenReturn(Optional.of(user));
        when(transactionRepository.findById(transactionId)).thenReturn(Optional.empty());

        // WHEN & THEN
        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> transactionService.updateTransaction(transactionId, newAmount, newCategoryName, newDescription, user.getName()));
        assertEquals("Transaction not found!", exception.getMessage());

        // VERIFY
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void updateTransaction_CategoryNotFound_ThrowsNotFoundException() {
        AppUser user = new AppUser();
        user.setName("existingUser");
        user.setId(1L);
        Transaction transaction = new Transaction();
        transaction.setId(10L);
        transaction.setUser(user);
        BigDecimal newAmount = new BigDecimal("50.00");
        String newCategoryName = "Food";
        String newDescription = "Lunch";

        when(appUserRepository.findByName(user.getName())).thenReturn(Optional.of(user));
        when(transactionRepository.findById(transaction.getId())).thenReturn(Optional.of(transaction));
        when(categoryRepository.findByNameIgnoreCase(newCategoryName)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> transactionService.updateTransaction(transaction.getId(), newAmount, newCategoryName, newDescription, user.getName()));
        assertEquals("Category not found!", exception.getMessage());

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void updateTransaction_Success() {
        // GIVEN
        AppUser owner = new AppUser();
        owner.setName("owner");
        owner.setId(1L);
        Transaction transaction = new Transaction();
        transaction.setUser(owner);
        transaction.setId(10L);
        Category oldCategory = new Category();
        oldCategory.setName("Bills");
        BigDecimal oldAmount = new BigDecimal("20.00");
        String oldDescription = "Coffee";

        transaction.setCategory(oldCategory);
        transaction.setAmount(oldAmount);
        transaction.setDescription(oldDescription);

        BigDecimal newAmount = new BigDecimal("50.00");
        Category newCategoryName = new Category();
        newCategoryName.setName("Food");
        String newDescription = "Lunch";

        when(appUserRepository.findByName(owner.getName())).thenReturn(Optional.of(owner));
        when(transactionRepository.findById(transaction.getId())).thenReturn(Optional.of(transaction));
        when(categoryRepository.findByNameIgnoreCase(newCategoryName.getName())).thenReturn(Optional.of(newCategoryName));

        transactionService.updateTransaction(transaction.getId(), newAmount, newCategoryName.getName(), newDescription, owner.getName());

        assertSame(newCategoryName, transaction.getCategory());
        assertEquals(newAmount, transaction.getAmount());
        assertEquals(newDescription, transaction.getDescription());

        verify(transactionRepository, times(1)).save(transaction);
    }
}
