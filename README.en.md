# Neighborhood directory and appointment booking

Browse four fictional shops, filter by service and district, and reserve one of three daily slots. The integration tests include simultaneous requests for the same appointment.

## Run locally

With JDK 17 and Maven, start the backend with `mvn spring-boot:run`. In a separate terminal in the project root, run `npm ci` and `npm run dev:h5` with Node.js 22+. The UI is at http://127.0.0.1:4187/ and the API listens on port 8097. The local demo uses H2 and fictional identities without authentication.

Run `mvn verify`, `npm run build:h5` and `npm run build:mp-weixin` to test and build both clients.

[Implementation notes](docs/design.md) · [中文说明与产品体验](README.md#友猫社区体验与交流) · [MIT sample code](LICENSE). The separate Youmao product, images and QR codes are excluded.
