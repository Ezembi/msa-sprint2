import { ApolloServer } from '@apollo/server';
import { startStandaloneServer } from '@apollo/server/standalone';
import { ApolloGateway, RemoteGraphQLDataSource } from '@apollo/gateway';

class AuthDataSource extends RemoteGraphQLDataSource {
    willSendRequest({ request, context }) {
        if (context.userId) {
            request.http.headers.set('x-user-id', context.userId);
        }
    }
}

const gateway = new ApolloGateway({
    serviceList: [
        { name: 'booking', url: 'http://booking-subgraph:4001' },
        { name: 'hotel', url: 'http://hotel-subgraph:4002' },
        { name: 'promocode', url: 'http://promocode-subgraph:4003' }
    ],
    buildService({ name, url }) {
        return new AuthDataSource({ url });
    }
});

const server = new ApolloServer({ gateway, subscriptions: false });

startStandaloneServer(server, {
  listen: { port: 4000 },
    context: async ({ req }) => {
        const userId = req.headers['x-user-id'];
        return { req, userId };
    },
}).then(({ url }) => {
    console.log(`🚀 Gateway ready at ${url}`);
});