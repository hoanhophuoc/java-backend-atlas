package bible.apidesign;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.grpc.test.autoconfigure.AutoConfigureTestGrpcTransport;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.grpc.client.ImportGrpcClients;

import bible.apidesign.proto.BookReply;
import bible.apidesign.proto.BookRequest;
import bible.apidesign.proto.CatalogServiceGrpc;
import bible.apidesign.proto.WatchRequest;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

@SpringBootTest
@AutoConfigureTestGrpcTransport
@ImportGrpcClients(types = CatalogServiceGrpc.CatalogServiceBlockingStub.class)
class GrpcCatalogTest {

    @Autowired
    private CatalogServiceGrpc.CatalogServiceBlockingStub stub;

    @Test
    void unaryGetBookReturnsTypedReply() {
        BookReply reply = stub.getBook(BookRequest.newBuilder().setId("book-1").build());
        assertThat(reply.getId()).isEqualTo("book-1");
        assertThat(reply.getTitle()).isEqualTo("Effective Java");
        assertThat(reply.getAuthor()).isEqualTo("Joshua Bloch");
        assertThat(reply.getYear()).isEqualTo(2018);
    }

    @Test
    void serverStreamingEmitsOneReplyPerRequestedBook() {
        Iterator<BookReply> replies = stub.watchBooks(WatchRequest.newBuilder()
                .addIds("book-1")
                .addIds("book-4")
                .build());
        List<String> titles = new ArrayList<>();
        replies.forEachRemaining(reply -> titles.add(reply.getTitle()));
        assertThat(titles).containsExactly("Effective Java", "Designing Data-Intensive Applications");
    }

    @Test
    void deadlineExceededCancelsSlowCall() {
        assertThatThrownBy(() -> stub.withDeadlineAfter(100, TimeUnit.MILLISECONDS)
                .slowBook(BookRequest.newBuilder().setId("book-1").build()))
                .isInstanceOf(StatusRuntimeException.class)
                .satisfies(error -> assertThat(Status.fromThrowable(error).getCode())
                        .isEqualTo(Status.Code.DEADLINE_EXCEEDED));
    }
}
