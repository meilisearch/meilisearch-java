package com.meilisearch.sdk;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import com.meilisearch.sdk.model.TasksQuery;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.Test;

class TaskHandlerUtilsTest {

    @Test
    void getTasksWithoutQueryFiltersByIndex() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            server.enqueue(new MockResponse().setBody("{\"results\":[]}"));
            Client client =
                    new Client(
                            new Config("http://" + server.getHostName() + ":" + server.getPort()));

            client.index("movies").getTasks();

            assertThat(server.takeRequest().getPath(), is(equalTo("/tasks?indexUids=movies")));
        }
    }

    @Test
    void addIndexUidToQueryWithParamNull() {
        final Config config = new Config("http://localhost:7700", "masterKey");
        TasksHandler classToTest = new TasksHandler(config);
        TasksQuery param = null;
        TasksQuery query = classToTest.addIndexUidToQuery("indexName", param);

        assertThat(query.toQuery(), is(equalTo("?indexUids=indexName")));
    }

    @Test
    void addIndexUidToQueryWithParam() {
        final Config config = new Config("http://localhost:7700", "masterKey");
        TasksHandler classToTest = new TasksHandler(config);
        TasksQuery param = new TasksQuery().setIndexUids(new String[] {});
        TasksQuery query = classToTest.addIndexUidToQuery("indexName", param);

        assertThat(query.toQuery(), is(equalTo("?indexUids=indexName")));
    }

    @Test
    void addIndexUidToQueryWithOneIndexUid() {
        final Config config = new Config("http://localhost:7700", "masterKey");
        TasksHandler classToTest = new TasksHandler(config);
        TasksQuery param = new TasksQuery().setIndexUids(new String[] {"indexName2"});
        TasksQuery query = classToTest.addIndexUidToQuery("indexName1", param);

        assertThat(query.toQuery(), is(equalTo("?indexUids=indexName2,indexName1")));
    }

    @Test
    void addIndexUidToQueryWithMultipleIndexUids() {
        final Config config = new Config("http://localhost:7700", "masterKey");
        TasksHandler classToTest = new TasksHandler(config);
        TasksQuery param =
                new TasksQuery()
                        .setIndexUids(
                                new String[] {
                                    "indexName2", "indexName3", "indexName4", "indexName5"
                                });
        TasksQuery query = classToTest.addIndexUidToQuery("indexName1", param);

        assertThat(
                query.toQuery(),
                is(equalTo("?indexUids=indexName2,indexName3,indexName4,indexName5,indexName1")));
    }
}
