import { ApolloServer } from '@apollo/server';
import { startStandaloneServer } from '@apollo/server/standalone';
import { buildSubgraphSchema } from '@apollo/subgraph';
import gql from 'graphql-tag';

const typeDefs = gql`
  type Booking @key(fields: "id") {
    id: ID!
    userId: String!
    hotelId: String!
    promoCode: String
    discountPercent: Float
  }

  type Query {
    bookingsByUser(userId: String!): [Booking]
  }

`;

const MOCKS = [
    { id: '1', userId: 'test-user-1', hotelId: 'test-hotel-1', promoCode: 'TESTCODE1', discountPercent: 20.0 },
    { id: '2', userId: 'test-user-1', hotelId: 'test-hotel-2', promoCode: 'TESTCODE2', discountPercent: 20.0 },
    { id: '3', userId: 'test-user-2', hotelId: 'test-hotel-2', promoCode: 'TESTCODE3', discountPercent: 99.0 },
    { id: '4', userId: 'test-user-3', hotelId: 'test-hotel-3', promoCode: null, discountPercent: null },
];

const resolvers = {
  Query: {
    bookingsByUser: async (_, { userId }, { req }) => {
        const headerUserId = req.headers['x-user-id'];
        if (!headerUserId || headerUserId !== userId) {
            throw new Error('Forbidden: access denied');
        }
        return MOCKS.filter(b => b.userId === userId);
    },
  },
  Booking: {
    __resolveReference: async ({ id }, { req }) => {
      const headerUserId = req.headers['x-user-id'];
      const booking = MOCKS.find(b => b.id === id);
      if (!booking) return null;
      if (!headerUserId || headerUserId !== booking.userId) {
        throw new Error('Forbidden: access denied');
      }
      return booking;
    },
  },
};

const server = new ApolloServer({
  schema: buildSubgraphSchema([{ typeDefs, resolvers }]),
});

startStandaloneServer(server, {
  listen: { port: 4001 },
  context: async ({ req }) => ({ req }),
}).then(() => {
  console.log('✅ Booking subgraph ready at http://localhost:4001/');
});
