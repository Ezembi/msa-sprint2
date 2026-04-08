import { ApolloServer } from '@apollo/server';
import { startStandaloneServer } from '@apollo/server/standalone';
import { buildSubgraphSchema } from '@apollo/subgraph';
import gql from 'graphql-tag';
import DataLoader from 'dataloader';

const MONOLITH_URL = process.env.MONOLITH_URL || 'http://localhost:8080';

const createHotelLoader = () => new DataLoader(async (ids) => {
    console.log(`Get hotels by ids: [${ids.join(', ')}]`);
    return Promise.all(
        ids.map(id =>
            fetch(`${MONOLITH_URL}/api/hotels/${id}`)
                .then(res => res.ok ? res.json() : null)
                .catch((error) => {
                    console.error(`Error on get info for hotel ${id}:`, error);
                    return null;
                })
        )
    );
});

const typeDefs = gql`
  extend schema @link(url: "https://specs.apollo.dev/federation/v2.0", import: ["@key", "@external", "@requires"])

  type Hotel @key(fields: "id") {
    id: ID!
    city: String
    rating: Float
    description: String
    operational: Boolean
    fullyBooked: Boolean
  }
  
  extend type Booking @key(fields: "id") {
    id: ID! @external
    hotelId: String! @external
    hotel: Hotel @requires(fields: "hotelId")
  }

  type Query {
    hotelsByIds(ids: [ID!]!): [Hotel]!
  }
`;

const resolvers = {
  Hotel: {
    __resolveReference: ({ id }, { hotelLoader }) => hotelLoader.load(id),
  },
  Booking: {
    hotel: ({ hotelId }, _, { hotelLoader }) => hotelLoader.load(hotelId),
  },
  Query: {
    hotelsByIds: async (_, { ids }, { hotelLoader }) => {
      const results = await hotelLoader.loadMany(ids);
      return results.filter(r => r !== null);
    },
  },
};

const server = new ApolloServer({
  schema: buildSubgraphSchema([{ typeDefs, resolvers }]),
});

startStandaloneServer(server, {
  listen: { port: 4002 },
  context: async () => ({ hotelLoader: createHotelLoader() }),
}).then(() => {
  console.log('✅ Hotel subgraph ready at http://localhost:4002/');
});
