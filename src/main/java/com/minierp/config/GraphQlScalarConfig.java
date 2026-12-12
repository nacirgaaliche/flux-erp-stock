package com.minierp.config;


import graphql.GraphQLContext;
import graphql.execution.CoercedVariables;
import graphql.language.StringValue;
import graphql.language.Value;
import graphql.schema.Coercing;
import graphql.schema.CoercingParseLiteralException;
import graphql.schema.CoercingParseValueException;
import graphql.schema.CoercingSerializeException;
import graphql.schema.GraphQLScalarType;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;

@Configuration
public class GraphQlScalarConfig {

    @Bean
    public RuntimeWiringConfigurer runtimeWiringConfigurer() {
        GraphQLScalarType instantScalar = GraphQLScalarType.newScalar()
                .name("Instant")
                .description("ISO-8601 instant scalar")
                .coercing(new Coercing<Instant, String>() {
                    @Override
                    public String serialize(
                            Object dataFetcherResult,
                            GraphQLContext graphQLContext,
                            Locale locale
                    ) throws CoercingSerializeException {
                        if (dataFetcherResult == null) {
                            return null;
                        }
                        if (dataFetcherResult instanceof Instant instant) {
                            return instant.toString();
                        }
                        if (dataFetcherResult instanceof String str) {
                            return str;
                        }
                        throw new CoercingSerializeException(
                                "Valeur Instant invalide : " + dataFetcherResult
                        );
                    }

                    @Override
                    public Instant parseValue(
                            Object input,
                            GraphQLContext graphQLContext,
                            Locale locale
                    ) throws CoercingParseValueException {
                        if (input == null) {
                            return null;
                        }
                        if (input instanceof Instant instant) {
                            return instant;
                        }
                        if (input instanceof String str) {
                            if (str.isBlank()) {
                                return null;
                            }
                            try {
                                return Instant.parse(str.trim());
                            } catch (DateTimeParseException ex) {
                                throw new CoercingParseValueException(
                                        "Format Instant attendu (ISO-8601) : " + str,
                                        ex
                                );
                            }
                        }
                        throw new CoercingParseValueException(
                                "Entrée Instant invalide : " + input
                        );
                    }

                    @Override
                    public Instant parseLiteral(
                            Value<?> input,
                            CoercedVariables variables,
                            GraphQLContext graphQLContext,
                            Locale locale
                    ) throws CoercingParseLiteralException {
                        if (input instanceof StringValue stringValue) {
                            String raw = stringValue.getValue();
                            if (raw == null || raw.isBlank()) {
                                return null;
                            }
                            try {
                                return Instant.parse(raw.trim());
                            } catch (DateTimeParseException ex) {
                                throw new CoercingParseLiteralException(
                                        "Littéral Instant invalide : " + raw,
                                        ex
                                );
                            }
                        }
                        throw new CoercingParseLiteralException(
                                "Littéral Instant doit être une chaîne ISO-8601."
                        );
                    }
                })
                .build();

        GraphQLScalarType localDateScalar = GraphQLScalarType.newScalar()
                .name("LocalDate")
                .description("ISO-8601 local date scalar")
                .coercing(new Coercing<LocalDate, String>() {
                    @Override
                    public String serialize(
                            Object dataFetcherResult,
                            GraphQLContext graphQLContext,
                            Locale locale
                    ) throws CoercingSerializeException {
                        if (dataFetcherResult == null) {
                            return null;
                        }
                        if (dataFetcherResult instanceof LocalDate date) {
                            return date.toString();
                        }
                        if (dataFetcherResult instanceof String str) {
                            return str;
                        }
                        throw new CoercingSerializeException(
                                "Valeur LocalDate invalide : " + dataFetcherResult
                        );
                    }

                    @Override
                    public LocalDate parseValue(
                            Object input,
                            GraphQLContext graphQLContext,
                            Locale locale
                    ) throws CoercingParseValueException {
                        if (input == null) {
                            return null;
                        }
                        if (input instanceof LocalDate date) {
                            return date;
                        }
                        if (input instanceof String str) {
                            if (str.isBlank()) {
                                return null;
                            }
                            try {
                                return LocalDate.parse(str.trim());
                            } catch (DateTimeParseException ex) {
                                throw new CoercingParseValueException(
                                        "Format LocalDate attendu (YYYY-MM-DD) : " + str,
                                        ex
                                );
                            }
                        }
                        throw new CoercingParseValueException(
                                "Entrée LocalDate invalide : " + input
                        );
                    }

                    @Override
                    public LocalDate parseLiteral(
                            Value<?> input,
                            CoercedVariables variables,
                            GraphQLContext graphQLContext,
                            Locale locale
                    ) throws CoercingParseLiteralException {
                        if (input instanceof StringValue stringValue) {
                            String raw = stringValue.getValue();
                            if (raw == null || raw.isBlank()) {
                                return null;
                            }
                            try {
                                return LocalDate.parse(raw.trim());
                            } catch (DateTimeParseException ex) {
                                throw new CoercingParseLiteralException(
                                        "Littéral LocalDate invalide : " + raw,
                                        ex
                                );
                            }
                        }
                        throw new CoercingParseLiteralException(
                                "Littéral LocalDate doit être une chaîne YYYY-MM-DD."
                        );
                    }
                })
                .build();

        return wiringBuilder -> wiringBuilder
                .scalar(instantScalar)
                .scalar(localDateScalar);
    }
}

