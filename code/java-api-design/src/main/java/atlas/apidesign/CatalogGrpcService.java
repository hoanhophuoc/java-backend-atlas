package atlas.apidesign;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PreDestroy;

import org.springframework.grpc.server.service.GrpcService;

import atlas.apidesign.proto.BookReply;
import atlas.apidesign.proto.BookRequest;
import atlas.apidesign.proto.CatalogServiceGrpc;
import atlas.apidesign.proto.WatchRequest;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

@GrpcService
public class CatalogGrpcService extends CatalogServiceGrpc.CatalogServiceImplBase {

    private final BookCatalog catalog;
    private final ScheduledExecutorService slowScheduler = Executors.newSingleThreadScheduledExecutor();

    public CatalogGrpcService(BookCatalog catalog) {
        this.catalog = catalog;
    }

    @Override
    public void getBook(BookRequest request, StreamObserver<BookReply> responseObserver) {
        catalog.findById(request.getId())
                .ifPresentOrElse(book -> {
                    responseObserver.onNext(reply(book));
                    responseObserver.onCompleted();
                }, () -> responseObserver.onError(Status.NOT_FOUND
                        .withDescription("Book " + request.getId() + " was not found")
                        .asRuntimeException()));
    }

    @Override
    public void watchBooks(WatchRequest request, StreamObserver<BookReply> responseObserver) {
        for (String id : request.getIdsList()) {
            catalog.findById(id).ifPresent(book -> responseObserver.onNext(reply(book)));
        }
        responseObserver.onCompleted();
    }

    @Override
    public void slowBook(BookRequest request, StreamObserver<BookReply> responseObserver) {
        slowScheduler.schedule(() -> catalog.findById(request.getId())
                .ifPresentOrElse(book -> {
                    responseObserver.onNext(reply(book));
                    responseObserver.onCompleted();
                }, () -> responseObserver.onError(Status.NOT_FOUND
                        .withDescription("Book " + request.getId() + " was not found")
                        .asRuntimeException())), 500, TimeUnit.MILLISECONDS);
    }

    @PreDestroy
    void shutdown() {
        slowScheduler.shutdownNow();
    }

    private static BookReply reply(Book book) {
        return BookReply.newBuilder()
                .setId(book.id())
                .setTitle(book.title())
                .setAuthor(book.author())
                .setYear(book.year())
                .build();
    }
}
