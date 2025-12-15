package generators;

import entities.Book;

import java.util.List;
import java.util.stream.Collectors;

public class LibraryDataGenerator {

    public List<Book> generateBooks(int count) {


        // Оптимизируем количество авторов и издателей
        int authorCount = Math.max(1, Math.min(count / 50, 1000));
        int publisherCount = Math.max(1, Math.min(count / 100, 500));

        AuthorGenerator authorGenerator = new AuthorGenerator();
        List<entities.Author> authors = authorGenerator.generateAuthors(authorCount);

        PublisherGenerator publisherGenerator = new PublisherGenerator();
        List<entities.Publisher> publishers = publisherGenerator.generatePublishers(publisherCount);

        List<Integer> authorIds = authors.stream().map(entities.Author::getAuthorId).collect(Collectors.toList());
        List<Integer> publisherIds = publishers.stream().map(entities.Publisher::getPublisherId).collect(Collectors.toList());
        List<records.Address> publisherAddresses = publishers.stream().map(entities.Publisher::getAddress).collect(Collectors.toList());

        BookGenerator bookGenerator = new BookGenerator(authorIds, publisherIds, publisherAddresses);
        List<Book> books = bookGenerator.generateBooks(count);

        return books;
    }

    public List<Book> generateBooksOptimized(int count) {

        int authorCount = Math.max(1, Math.min(count / 50, 1000));
        int publisherCount = Math.max(1, Math.min(count / 100, 500));

        AuthorGenerator authorGenerator = new AuthorGenerator();
        List<entities.Author> authors = authorGenerator.generateAuthorsOptimized(authorCount);

        PublisherGenerator publisherGenerator = new PublisherGenerator();
        List<entities.Publisher> publishers = publisherGenerator.generatePublishersOptimized(publisherCount);

        List<Integer> authorIds = authors.stream().map(entities.Author::getAuthorId).collect(Collectors.toList());
        List<Integer> publisherIds = publishers.stream().map(entities.Publisher::getPublisherId).collect(Collectors.toList());
        List<records.Address> publisherAddresses = publishers.stream().map(entities.Publisher::getAddress).collect(Collectors.toList());

        BookGenerator bookGenerator = new BookGenerator(authorIds, publisherIds, publisherAddresses);
        List<Book> books = bookGenerator.generateBooksOptimized(count);
        return books;
    }
}