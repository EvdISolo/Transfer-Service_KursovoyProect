package com.example.transferservice.service;

import com.example.transferservice.model.Card;
import com.example.transferservice.repository.CardRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CardService {
    private final CardRepository cardRepository;

    public CardService(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    public List<Card> getAllCards() {
        return cardRepository.findAll();
    }

    public Card getCardByNumber(String cardNumber) {
        return cardRepository.findById(cardNumber)
                .orElseThrow(() -> new RuntimeException("Card not found: " + cardNumber));
    }

    public Card saveCard(Card card) {
        return cardRepository.save(card);
    }
}