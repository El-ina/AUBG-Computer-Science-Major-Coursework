#include <iostream>
#include <bitset>
#include <iomanip>
#include <string>
#include <cstdint>

using namespace std;

// Structs ===========================================================================

// Cache -----------------------------------------------------------------------------

// A Block contains: stale bit, valid bit, dirty bit | tag | word1, word2
struct Block
{
    bool staleBit = false;
    bool validBit = false;
    bool dirtyBit = false;

    uint16_t tag = 0; // in reality, the tag is 12 bits

    uint16_t words[2] = {}; // two words, each 2 bytes (16 bits)
};

// Each Line contains two Blocks (two-way associative cache)
struct Line
{
    Block blocks[2];

    // the first block is set to stale and the second one to fresh
    Line() {
        blocks[0].staleBit = true;
        // blocks[1]'s stale bit is already false by default
    }
};

// Cache contains 8 Lines
struct Cache
{
    Line lines[8];
};


// RAM -------------------------------------------------------------------------------

// RAM contains 512 2-byte (16-bit) words
struct RAM
{
    uint16_t words[512] = {};
};

// Register File ---------------------------------------------------------------------

// The Register File contains 8 general-purpose registers, each one word (16 bits) long
struct RegisterFile
{
    uint16_t registers[8] = {};
};


// Functions =========================================================================

// Register functions ----------------------------------------------------------------

int getRegister()
{
    int reg = -1;
    cin >> reg;

    return reg;
}

bool isValidRegister(const int reg)
{
    if (reg < 0 || reg > 7)
    {
        return false;
    }

    return true;
}

// Immediate functions ---------------------------------------------------------------

int getImmediate()
{
    int imm = -1;
    cin >> imm;

    return imm;
}

bool isValidImmediate(const int imm)
{
    // RAM can contain a word up to 16 bits long
    // 2^16 = 65 536, but the immediate can be 0, so values go from 0 to 65 535
    if (imm < 0 || imm > 65535)
    {
        return false;
    }

    return true;
}


// Memory address functions ----------------------------------------------------------

string getAddress()
{
    int address;
    cin >> address;

    // RAM can only contain up to 512 words
    if (address < 0 || address > 511)
    {
        return "ERROR";
    }

    // the address is a 16-bit-long binary number which is going to be treated as a string
    return bitset<16>(address).to_string();

    // ADDRESS (TAG | LINE INDEX | BLOCK OFFSET):
    //    -> Indices 0-11: Tag (identifies which one (if either) of the two blocks in the line will be taken)
    //    -> Indices 12-14: Line Index
    //    -> Index 15: Block Offset (identifies which one of the two words in the block will be taken)
}

int getTag(const string& address)
{
    const string tagSubstring = address.substr(0, 12); // the tag is 12 chars long (indices 0 through 11)
    return stoi(tagSubstring, nullptr, 2);
}

int getLineIndex(const string& address)
{
    const string lineIndexSubstring = address.substr(12, 3); // the line index is 3 chars long (indices 12 through 14)
    return stoi(lineIndexSubstring, nullptr, 2);
}

int getBlockOffset(const string& address)
{
    const string blockOffsetSubstring = address.substr(15, 1); // the block offset is 1 char long (index 15)
    return stoi(blockOffsetSubstring, nullptr, 2);
}

// Lookup functions ------------------------------------------------------------------

int isCacheHit(const Cache& cache, const int tag, const int lineIndex)
{
    // a cache lookup is successful when the index matches, the tag matches a block's tag, and the valid bit is set to true
    const Line line = cache.lines[lineIndex];

    for (int i = 0; i < size(line.blocks); i++)
    {
        Block block = line.blocks[i];

        // if a match was found, return the index of the block in which it was it found
        if(block.tag == tag && block.validBit == true) return i;
    }

    return -1; // at this point, a match was not found
}

void updateStaleBit(Cache& cache, const int lineIndex, const int usedBlockIndex)
{
    Line& line = cache.lines[lineIndex];
    for (int i = 0; i < size(line.blocks); i++)
    {
        if (i == usedBlockIndex) line.blocks[i].staleBit = false; // the most recently used data is the one that is not stale
        else line.blocks[i].staleBit = true;
    }
}

int handleMiss(RAM& ram, Cache& cache, const int lineIndex, const int tag)
{
    Line& line = cache.lines[lineIndex];
    int blockToBeReplacedIndex = -1;

    // the block to be filled with the relevant data is the one which holds stale data
    for (int i = 0; i < size(line.blocks); i++)
    {
        if (line.blocks[i].staleBit == true)
        {
            blockToBeReplacedIndex = i;
            break;
        }
    }

    Block& blockToBeReplaced = line.blocks[blockToBeReplacedIndex];

    // if the block which is going to be replaced contains "dirty" data (that needs to be written back), write it back to RAM
    if (blockToBeReplaced.validBit == true && blockToBeReplaced.dirtyBit == true)
    {
        // memory address: Tag | Index | Block Offset
        const int memoryAddressBase = stoi(bitset<12>(blockToBeReplaced.tag).to_string() + bitset<3>(lineIndex).to_string() + "0", nullptr, 2);

        // the whole block's contents need to be written back into RAM, so there are as many memory addresses the program needs to access as there are words in the block
        for (int i = 0; i < size(blockToBeReplaced.words); i++)
        {
            const int memoryAddress = memoryAddressBase + i;
            ram.words[memoryAddress] = blockToBeReplaced.words[i];
        }
    }

    // load the new data for the block from RAM
    // memory address: Tag (from the provided address) | Index (from the provided address) | Block Offset
    const int baseAddress = stoi(bitset<12>(tag).to_string() + bitset<3>(lineIndex).to_string() + "0",nullptr, 2);

    // again, we want to fetch the whole block from RAM, so we access as many memory addresses as there are words in the block
    for (int i = 0; i < size(blockToBeReplaced.words); i++)
    {
        // store the data obtained from RAM
        blockToBeReplaced.words[i] = ram.words[baseAddress + i];
    }

    // store the new tag
    blockToBeReplaced.tag = tag;

    // the block now contains valid and current data (the program just fetched it from RAM)
    blockToBeReplaced.validBit = true;
    blockToBeReplaced.dirtyBit = false;

    updateStaleBit(cache, lineIndex, blockToBeReplacedIndex); // flip the blocks' stale bits

    return blockToBeReplacedIndex; // return the index of the block with the relevant data
}

// Printing functions ----------------------------------------------------------------

void printCache(const Cache& cache)
{
    cout << left << setw(3) << "L" << setw(3) << "B" << setw(3) << "S" << setw(3) << "V" << setw(3) << "D" << setw(6) << "W1" << setw(6) << "W2" << endl;

    for (int l = 0; l < size(cache.lines); l++)
    {
        for (int b = 0; b < size(cache.lines[l].blocks); b++)
        {
            const Block& block = cache.lines[l].blocks[b];

            cout << left << setw(3) << l << setw(3) << b << setw(3) << block.staleBit << setw(3) << block.validBit << setw(3) << block.dirtyBit << setw(6) << block.words[0] << setw(6) << block.words[1] << endl;
        }
    }
}

void printRAM(const RAM& ram)
{
    cout << left << setw(7) << "ADDR" << setw(7) << "VALUE" << endl;

    for (int a = 0; a < size(ram.words); a++)
    {
        cout << left << setw(7) << a << setw(7) << ram.words[a] << endl;
    }
}

int main()
{
    char command;

    Cache cache;
    RAM ram;
    RegisterFile registerFile;

    cout << "PROGRAM STARTED" << endl;

    while (true)
    {
        cout << "$ ";
        cin >> command;
        char lowerCommand = (char) tolower(command);

        if (lowerCommand == 'l' || lowerCommand == 's')
        {
            // take the register
            const int reg = getRegister();
            if (!isValidRegister(reg))
            {
                cout << "Invalid register value! Try again!" << endl;

                // prevent parts of this input from leaking into the next command
                cin.clear();
                cin.ignore(10000, '\n');
                continue;
            }

            // take the memory address
            string address = getAddress();
            if (address == "ERROR")
            {
                cout << "Invalid memory address value! Try again!" << endl;

                // prevent parts of this input from leaking into the next command
                cin.clear();
                cin.ignore(10000, '\n');
                continue;
            }

            // split the memory address into its parts
            const int tag = getTag(address);
            const int lineIndex = getLineIndex(address);
            const int blockOffset = getBlockOffset(address);

            // look up the address in cache
            int cacheBlockIndex = isCacheHit(cache, tag, lineIndex);

            if (cacheBlockIndex == -1)
            {
                handleMiss(ram, cache, lineIndex, tag); // bring up the data from RAM
            }

            // now we should have a matching block
            cacheBlockIndex = isCacheHit(cache, tag, lineIndex);

            if (lowerCommand == 'l')
            {
                // store the looked up word into the register file
                registerFile.registers[reg] = cache.lines[lineIndex].blocks[cacheBlockIndex].words[blockOffset];
            }

            else
            {
                // store the register value in cache
                cache.lines[lineIndex].blocks[cacheBlockIndex].words[blockOffset] = registerFile.registers[reg];
                cache.lines[lineIndex].blocks[cacheBlockIndex].dirtyBit = true; // let it be known that the data in cache now differs from the data in RAM
            }

            updateStaleBit(cache, lineIndex, cacheBlockIndex);
        }

        else if (lowerCommand == 'c')
        {
            const int reg = getRegister();
            if (!isValidRegister(reg))
            {
                cout << "Invalid register value! Try again!" << endl;

                // prevent parts of this input from leaking into the next command
                cin.clear();
                cin.ignore(10000, '\n');
                continue;
            }

            const int imm = getImmediate();
            if (!isValidImmediate(imm))
            {
                cout << "Invalid immediate value! Try again!" << endl;

                // prevent parts of this input from leaking into the next command
                cin.clear();
                cin.ignore(10000, '\n');
                continue;
            }

            registerFile.registers[reg] = imm;
        }

        else if (lowerCommand == 'q'){
            cout << "PROGRAM ENDED" << endl;
            return 0;
        }

        else if(lowerCommand == 'p')
        {
            char secondArg;
            cin >> secondArg;
            secondArg = (char) tolower(secondArg);

            if (secondArg == 'c')
            {
                printCache(cache);
            }

            else if (secondArg == 'r')
            {
                printRAM(ram);
            }

            else
            {
                cout << "Invalid command! Try again!" << endl;

                // prevent parts of this input from leaking into the next command
                cin.clear();
                cin.ignore(10000, '\n');
                continue;
            }
        }

        else if (lowerCommand == 'i')
        {
            for (Line& line : cache.lines)
            {
                for (Block& block : line.blocks)
                {
                    block.validBit = false; // invalidate the block
                }
            }
        }

        else
        {
            cout << "Invalid command! Try again!" << endl;

            // prevent parts of this input from leaking into the next command
            cin.clear();
            cin.ignore(10000, '\n');
        }
    }
}