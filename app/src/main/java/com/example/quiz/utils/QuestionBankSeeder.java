package com.example.quiz.utils;

import com.example.quiz.business.QuestionService;
import com.example.quiz.model.AnswerChoice;
import com.example.quiz.model.Question;

import java.util.Arrays;
import java.util.List;

/** Seeds the offline question bank once, using data generated locally. */
public final class QuestionBankSeeder {
    private final QuestionService questionService;

    public QuestionBankSeeder(QuestionService questionService) {
        this.questionService = questionService;
    }

    public void seedIfNeeded() {
        if (questionService.getQuestionCount("programming") >= 334
            && questionService.getQuestionCount("networking") >= 333
            && questionService.getQuestionCount("database") >= 333) return;

        seedCategory("programming", 334, programmingTopics());
        seedCategory("networking", 333, networkingTopics());
        seedCategory("database", 333, databaseTopics());
    }

    private void seedCategory(String categoryId, int count, List<String> topics) {
        int existing = questionService.getQuestionCount(categoryId);
        if (existing >= count) return;
        for (int i = existing; i < count; i++) {
            String topic = topics.get(i % topics.size());
            int variant = i + 1;
            AnswerChoice correct = AnswerChoice.values()[i % 4];
            List<String> choices = buildChoices(topic, correct, variant);
            String text = "(" + categoryId.substring(0, 1).toUpperCase() + variant + ") "
                    + topic + " — Quelle affirmation est correcte pour ce concept ?";
            String explanation = "Pour " + topic + ", le choix " + correct.name()
                    + " décrit correctement le concept. Les trois autres propositions sont des formulations incorrectes ou incomplètes.";
            questionService.addQuestion(new Question(
                    "seed-" + categoryId + "-" + variant, categoryId, text, choices, correct, explanation));
        }
    }

    private List<String> buildChoices(String topic, AnswerChoice correct, int variant) {
        String[] choices = new String[4];
        choices[0] = topic + " est une pratique secondaire qui dépend uniquement du stockage distant";
        choices[1] = topic + " contient une règle ambiguë qui doit toujours être évitée";
        choices[2] = topic + " est utilisé sans aucun objectif précis dans ce contexte";
        choices[3] = topic + " fournit une définition structurée, fiable et applicable";
        choices[correct.ordinal()] = topic + " est appliqué correctement avec les principes standards et une définition adaptée (variante " + variant + ")";
        return Arrays.asList(choices);
    }

    private List<String> programmingTopics() {
        return Arrays.asList("Encapsulation", "Héritage", "Polymorphisme", "Abstraction", "Classes Java", "Interfaces", "Constructeurs", "Exceptions", "Collections", "Boucles", "Méthodes", "Packages", "Variables", "Types primitifs", "Mémoire heap", "Garbage Collector", "Threads", "Synchronisation", "Design Pattern Singleton", "Design Pattern Bridge", "MVC", "SOLID", "JUnit", "Algorithmes", "Complexité", "Recursivité", "Tables de hachage", "Arbres", "Graphes", "Git");
    }

    private List<String> networkingTopics() {
        return Arrays.asList("Adresse IP", "Masque de sous-réseau", "Passerelle", "DNS", "DHCP", "TCP", "UDP", "HTTP", "HTTPS", "Ports", "Modèle OSI", "Modèle TCP/IP", "Routage", "Switch", "Routeur", "VLAN", "NAT", "Firewall", "VPN", "IPv4", "IPv6", "ARP", "ICMP", "TLS", "Serveur web", "Proxy", "Latence", "Débit", "Wi-Fi", "Sécurité réseau");
    }

    private List<String> databaseTopics() {
        return Arrays.asList("Clé primaire", "Clé étrangère", "Normalisation", "Première forme normale", "Jointure", "Index", "Transaction", "ACID", "SELECT", "INSERT", "UPDATE", "DELETE", "Contraintes", "Vue SQL", "Procédure stockée", "Trigger", "GROUP BY", "HAVING", "Sous-requête", "Intégrité référentielle", "SQLite", "CRUD", "Schéma", "Entité", "Attribut", "Relation", "NULL", "Sauvegarde", "Migration", "Optimisation");
    }
}
