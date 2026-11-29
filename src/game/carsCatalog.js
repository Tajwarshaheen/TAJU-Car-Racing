export const CARS_CATALOG = [
  {
    id: 'taju_redline',
    name: 'TAJU GT-R Redline',
    category: 'FACTORY FLAGSHIP',
    topSpeed: 84,
    acceleration: 88,
    handling: 82,
    unlockCost: 0,
    assetPath: '/assets/cars/taju_redline.svg'
  },
  {
    id: 'taju_stealth',
    name: 'TAJU Stealth GT',
    category: 'CARBON WIDEBODY',
    topSpeed: 89,
    acceleration: 80,
    handling: 90,
    unlockCost: 0,
    assetPath: '/assets/cars/taju_stealth.svg'
  },
  {
    id: 'taju_apex',
    name: 'TAJU Apex Proto',
    category: 'TRACK PROTOTYPE',
    topSpeed: 97,
    acceleration: 94,
    handling: 92,
    unlockCost: 1500,
    assetPath: '/assets/cars/taju_apex.svg'
  }
];

export function getCarById(carId) {
  return CARS_CATALOG.find((car) => car.id === carId) || CARS_CATALOG[0];
}
