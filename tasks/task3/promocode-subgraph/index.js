import { ApolloServer } from '@apollo/server';
import { startStandaloneServer } from '@apollo/server/standalone';
import { buildSubgraphSchema } from '@apollo/subgraph';
import gql from 'graphql-tag';

const typeDefs = gql`
  extend schema @link(url: "https://specs.apollo.dev/federation/v2.0", import: ["@key", "@external", "@requires", "@override"])

  extend type Booking @key(fields: "id") {
    id: ID! @external
    promoCode: String @external
    discountPercent: Float! @override(from: "booking") @requires(fields: "promoCode")
    discountInfo: DiscountInfo @requires(fields: "promoCode")
  }
  
  type DiscountInfo {
    isValid: Boolean!
    discount: Float!
    description: String
  }
  
  type Query {
    activePromoCodes: [String!]!
  }

`;

const MOCKS = new Map([
    ['TESTCODE1', { isValid: true, discount: 10.0, description: '10% off' }],
    ['TESTCODE2', { isValid: true, discount: 20.0, description: '20% off' }],
    ['TESTCODE3', { isValid: true, discount: 99.0, description: '99% off' }],
]);

const resolvers = {
    Query: {
        activePromoCodes: () => [...MOCKS.keys()],
    },
    Booking: {
        discountPercent: (booking) => {
            return MOCKS.get(booking.promoCode)?.discount ?? null;
        },
        discountInfo: (booking) => {
            const info = MOCKS.get(booking.promoCode);
            if (!info) {
                return {
                    isValid: false,
                    discount: null,
                    description: booking.promoCode ? 'Invalid or expired promo code' : 'No valid promo code applied',
                };
            }
            return info;
        }
    },
};

const server = new ApolloServer({
    schema: buildSubgraphSchema([{ typeDefs, resolvers }]),
});

startStandaloneServer(server, {
    listen: { port: 4003 },
    context: async ({ req }) => ({ req }),
}).then(() => {
    console.log('✅ Promocode subgraph ready at http://localhost:4003/');
});
